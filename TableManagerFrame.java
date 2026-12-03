package hospitalsystem;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class TableManagerFrame extends JFrame {
    private Connection connection = null;
    private Statement statement = null;
    private ResultSet resultSet = null;
    private ResultSetMetaData metaData = null;
    private String query;
    private int curRow = 0;

    private JTextField[] fields;
    private JTextField txtSearch;

    private JButton previousButton;
    private JButton nextButton;
    private JButton updateRecord;
    private JButton deleteRecord;
    private JButton addRecord;
    private JButton saveRecord;
    private JButton cancelButton;

    private JTable dataTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public TableManagerFrame(String title, String tableName, String[] labels) {
        super(title);
        this.query = "SELECT * FROM " + tableName;
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        JLabel headerLabel = new JLabel(title);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        headerLabel.setForeground(new Color(0, 105, 130));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Search:"));
        txtSearch = new JTextField(15);
        searchPanel.add(txtSearch);

        topPanel.add(headerLabel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        JPanel fieldsPanel = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            fieldsPanel.add(new JLabel(labels[i]));
            fields[i] = new JTextField(15);
            fieldsPanel.add(fields[i]);
        }
        leftPanel.add(fieldsPanel, BorderLayout.NORTH);

        JPanel buttonsContainer = new JPanel(new GridLayout(3, 1, 5, 5));
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        previousButton = new JButton("Previous");
        nextButton = new JButton("Next");
        navPanel.add(previousButton);
        navPanel.add(nextButton);

        JPanel crudPanel1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        updateRecord = new JButton("Update Record");
        deleteRecord = new JButton("Delete Record");
        addRecord = new JButton("Add Record");
        crudPanel1.add(updateRecord);
        crudPanel1.add(deleteRecord);
        crudPanel1.add(addRecord);

        JPanel crudPanel2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        saveRecord = new JButton("Save New Record");
        cancelButton = new JButton("Cancel New Record");
        saveRecord.setEnabled(false);
        cancelButton.setEnabled(false);
        crudPanel2.add(saveRecord);
        crudPanel2.add(cancelButton);

        buttonsContainer.add(navPanel);
        buttonsContainer.add(crudPanel1);
        buttonsContainer.add(crudPanel2);
        leftPanel.add(buttonsContainer, BorderLayout.CENTER);

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        dataTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        dataTable.setRowSorter(sorter);
        JScrollPane scrollPane = new JScrollPane(dataTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Table Records"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, scrollPane);
        splitPane.setDividerLocation(375);
        add(splitPane, BorderLayout.CENTER);

        nextButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                nextButtonActionPerformed();
            }
        });

        previousButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                previousButtonActionPerformed();
            }
        });

        updateRecord.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                updateButtonActionPerformed();
            }
        });

        deleteRecord.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                deleteRecordActionPerformed();
            }
        });

        addRecord.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                addRecordActionPerformed();
            }
        });

        saveRecord.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                saveRecordActionPerformed();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                cancelButtonActionPerformed();
            }
        });

        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = txtSearch.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
                }
            }
        });

        dataTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewRow = dataTable.getSelectedRow();
                if (viewRow >= 0 && !saveRecord.isEnabled()) {
                    int modelRow = dataTable.convertRowIndexToModel(viewRow);
                    try {
                        resultSet.absolute(modelRow + 1);
                        displayCurrentRow();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(TableManagerFrame.this, ex.getMessage());
                    }
                }
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeResources();
            }
        });

        doConnect();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 455);
        setLocationRelativeTo(null);
    }

    public void doConnect() {
        try {
            String url = "jdbc:mysql://localhost:3306/hospital_db";
            String username = "root";
            String password = "";

            connection = DriverManager.getConnection(url, username, password);
            statement = connection.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
            resultSet = statement.executeQuery(query);
            metaData = resultSet.getMetaData();

            loadTableData();

            if (resultSet.first()) {
                displayCurrentRow();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadTableData() throws SQLException {
        Statement tableStmt = connection.createStatement();
        ResultSet tableRs = tableStmt.executeQuery(query);
        ResultSetMetaData rsMeta = tableRs.getMetaData();
        int columnCount = rsMeta.getColumnCount();

        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);

        for (int i = 1; i <= columnCount; i++) {
            tableModel.addColumn(rsMeta.getColumnName(i));
        }

        while (tableRs.next()) {
            Object[] rowData = new Object[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                rowData[i - 1] = tableRs.getObject(i);
            }
            tableModel.addRow(rowData);
        }
        tableRs.close();
        tableStmt.close();
    }

    private void displayCurrentRow() throws SQLException {
        for (int i = 0; i < fields.length; i++) {
            fields[i].setText(resultSet.getString(i + 1));
        }
    }

    private void updateFieldsInResultSet() throws Exception {
        for (int i = 0; i < fields.length; i++) {
            String val = fields[i].getText().trim();
            int colType = metaData.getColumnType(i + 1);
            if (colType == Types.INTEGER || colType == Types.SMALLINT || colType == Types.TINYINT) {
                resultSet.updateInt(i + 1, Integer.parseInt(val));
            } else if (colType == Types.DOUBLE || colType == Types.FLOAT || colType == Types.DECIMAL) {
                resultSet.updateDouble(i + 1, Double.parseDouble(val));
            } else {
                resultSet.updateString(i + 1, val);
            }
        }
    }

    private void nextButtonActionPerformed() {
        try {
            if (resultSet.next()) {
                displayCurrentRow();
            } else {
                resultSet.previous();
                JOptionPane.showMessageDialog(this, "End of File");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void previousButtonActionPerformed() {
        try {
            if (resultSet.previous()) {
                displayCurrentRow();
            } else {
                resultSet.next();
                JOptionPane.showMessageDialog(this, "Start of File");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateButtonActionPerformed() {
        try {
            updateFieldsInResultSet();
            resultSet.updateRow();
            loadTableData();
            JOptionPane.showMessageDialog(this, "Updated");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void addRecordActionPerformed() {
        try {
            curRow = resultSet.getRow();
            for (int i = 0; i < fields.length; i++) {
                fields[i].setText("");
            }

            nextButton.setEnabled(false);
            previousButton.setEnabled(false);
            updateRecord.setEnabled(false);
            deleteRecord.setEnabled(false);
            addRecord.setEnabled(false);

            saveRecord.setEnabled(true);
            cancelButton.setEnabled(true);
        } catch (SQLException sqlEx) {
            JOptionPane.showMessageDialog(this, sqlEx.getMessage());
        }
    }

    private void cancelButtonActionPerformed() {
        try {
            if (curRow > 0) {
                resultSet.absolute(curRow);
                displayCurrentRow();
            }

            nextButton.setEnabled(true);
            previousButton.setEnabled(true);
            updateRecord.setEnabled(true);
            deleteRecord.setEnabled(true);
            addRecord.setEnabled(true);

            saveRecord.setEnabled(false);
            cancelButton.setEnabled(false);
        } catch (SQLException sqlEx) {
            JOptionPane.showMessageDialog(this, sqlEx.getMessage());
        }
    }

    private void saveRecordActionPerformed() {
        try {
            resultSet.moveToInsertRow();
            updateFieldsInResultSet();
            resultSet.insertRow();

            resultSet.close();
            statement.close();

            statement = connection.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
            resultSet = statement.executeQuery(query);
            metaData = resultSet.getMetaData();
            loadTableData();

            if (resultSet.next()) {
                displayCurrentRow();
            }

            nextButton.setEnabled(true);
            previousButton.setEnabled(true);
            updateRecord.setEnabled(true);
            deleteRecord.setEnabled(true);
            addRecord.setEnabled(true);

            saveRecord.setEnabled(false);
            cancelButton.setEnabled(false);

            JOptionPane.showMessageDialog(this, "Record saved.");
        } catch (Exception sqlEx) {
            JOptionPane.showMessageDialog(this, sqlEx.getMessage());
        }
    }

    private void deleteRecordActionPerformed() {
        try {
            resultSet.deleteRow();
            resultSet.close();
            statement.close();

            statement = connection.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
            resultSet = statement.executeQuery(query);
            metaData = resultSet.getMetaData();
            loadTableData();

            if (resultSet.next()) {
                displayCurrentRow();
            } else {
                for (int i = 0; i < fields.length; i++) {
                    fields[i].setText("");
                }
            }

            JOptionPane.showMessageDialog(this, "Record Deleted.");
        } catch (SQLException sqlEx) {
            JOptionPane.showMessageDialog(this, sqlEx.getMessage());
        }
    }

    private void closeResources() {
        try {
            if (resultSet != null) resultSet.close();
            if (statement != null) statement.close();
            if (connection != null) connection.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
