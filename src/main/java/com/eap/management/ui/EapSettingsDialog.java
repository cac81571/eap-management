package com.eap.management.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.nio.file.Path;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import com.eap.management.config.DeployMode;
import com.eap.management.config.EapSettings;
import com.eap.management.process.ConsoleEncoding;

public class EapSettingsDialog extends JDialog {
    private final JTextField home = new JTextField();
    private final JTextField configFile = new JTextField();
    private final JTextField bindAddress = new JTextField();
    private final JTextField httpPort = new JTextField();
    private final JTextField managementPort = new JTextField();
    private final JTextField debugPort = new JTextField();
    private final JTextField extraArgs = new JTextField();
    private final JTextField managementUser = new JTextField();
    private final JPasswordField managementPassword = new JPasswordField();
    private final JComboBox<String> consoleEncoding = new JComboBox<>(
            ConsoleEncoding.choices().toArray(String[]::new));
    private final JCheckBox consoleWindow = new JCheckBox("コンソールウィンドウで起動");
    private final JRadioButton directoryMode = new JRadioButton("ディレクトリコピー (standalone/deployments)");
    private final JRadioButton cliMode = new JRadioButton("jboss-cli");
    private final JButton createManagementUser = new JButton("管理ユーザを作成");
    private boolean accepted;
    private Runnable onCreateManagementUser = () -> {
    };

    public EapSettingsDialog(JFrame owner, EapSettings settings) {
        super(owner, "EAP 設定", true);
        setLayout(new BorderLayout(8, 8));

        home.setText(settings.getHome());
        configFile.setText(settings.getConfigFile());
        bindAddress.setText(settings.getBindAddress());
        httpPort.setText(String.valueOf(settings.getHttpPort()));
        managementPort.setText(String.valueOf(settings.getManagementPort()));
        debugPort.setText(String.valueOf(settings.getDebugPort()));
        extraArgs.setText(settings.getExtraArgs());
        managementUser.setText(settings.getManagementUser());
        managementPassword.setText(settings.getManagementPassword());
        consoleEncoding.setSelectedItem(ConsoleEncoding.normalize(settings.getConsoleEncoding()));
        consoleWindow.setSelected(settings.isConsoleWindow());
        consoleWindow.setToolTipText("オンにすると EAP ログは別コンソールに表示されます");
        directoryMode.setSelected(settings.getDeployMode() == DeployMode.DIRECTORY);
        cliMode.setSelected(settings.getDeployMode() == DeployMode.CLI);
        ButtonGroup group = new ButtonGroup();
        group.add(directoryMode);
        group.add(cliMode);

        JButton browse = new JButton("参照");
        browse.addActionListener(e -> {
            Path selected = UiUtils.chooseDirectory(this, "EAP ホームを選択",
                    home.getText().isBlank() ? null : Path.of(home.getText()));
            if (selected != null) {
                home.setText(selected.toAbsolutePath().toString());
            }
        });
        JPanel homeRow = new JPanel(new BorderLayout(8, 0));
        homeRow.add(home, BorderLayout.CENTER);
        homeRow.add(browse, BorderLayout.EAST);

        JLabel authHint = new JLabel("任意。認証が必要なときだけ入力。空のままなら jboss-cli は認証なし");
        authHint.setForeground(javax.swing.UIManager.getColor("Label.disabledForeground"));
        Icons.apply(createManagementUser, Icons.plus());
        createManagementUser.addActionListener(e -> onCreateManagementUser.run());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints gbc = UiUtils.formConstraints();
        UiUtils.addFormRow(form, gbc, 0, "EAP ホーム", homeRow);
        UiUtils.addFormRow(form, gbc, 1, "設定ファイル (-c)", configFile);
        UiUtils.addFormRow(form, gbc, 2, "バインドアドレス", bindAddress);
        UiUtils.addFormRow(form, gbc, 3, "HTTP ポート", httpPort);
        UiUtils.addFormRow(form, gbc, 4, "管理ポート", managementPort);
        UiUtils.addFormRow(form, gbc, 5, "デバッグポート", debugPort);
        UiUtils.addFormRow(form, gbc, 6, "追加引数", extraArgs);
        UiUtils.addFormRow(form, gbc, 7, "ログ文字コード", consoleEncoding);
        UiUtils.addFormRow(form, gbc, 8, "", consoleWindow);
        JLabel consoleHint = new JLabel("オンにすると EAP ログは別コンソールに表示されます");
        consoleHint.setForeground(javax.swing.UIManager.getColor("Label.disabledForeground"));
        UiUtils.addFormRow(form, gbc, 9, "", consoleHint);
        UiUtils.addFormRow(form, gbc, 10, "管理ユーザ（任意）", managementUser);
        UiUtils.addFormRow(form, gbc, 11, "管理パスワード（任意）", managementPassword);
        UiUtils.addFormRow(form, gbc, 12, "", authHint);
        UiUtils.addFormRow(form, gbc, 13, "", createManagementUser);
        UiUtils.addFormRow(form, gbc, 14, "デプロイ方式", directoryMode);
        gbc.gridy = 15;
        gbc.gridx = 1;
        form.add(cliMode, gbc);

        JButton ok = new JButton("保存");
        JButton cancel = new JButton("キャンセル");
        ok.addActionListener(e -> {
            if (parsePort(httpPort.getText(), "HTTP ポート") < 0
                    || parsePort(managementPort.getText(), "管理ポート") < 0
                    || parsePort(debugPort.getText(), "デバッグポート") < 0) {
                return;
            }
            accepted = true;
            dispose();
        });
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(ok);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(640, 720);
        setLocationRelativeTo(owner);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void setOnCreateManagementUser(Runnable onCreateManagementUser) {
        this.onCreateManagementUser = onCreateManagementUser == null ? () -> {
        } : onCreateManagementUser;
    }

    public void applyTo(EapSettings settings) {
        settings.setHome(home.getText().trim());
        settings.setConfigFile(configFile.getText().trim());
        settings.setBindAddress(bindAddress.getText().trim());
        settings.setHttpPort(parsePort(httpPort.getText(), "HTTP ポート"));
        settings.setManagementPort(parsePort(managementPort.getText(), "管理ポート"));
        settings.setDebugPort(parsePort(debugPort.getText(), "デバッグポート"));
        settings.setExtraArgs(extraArgs.getText().trim());
        settings.setConsoleEncoding((String) consoleEncoding.getSelectedItem());
        settings.setConsoleWindow(consoleWindow.isSelected());
        settings.setManagementUser(managementUser.getText());
        settings.setManagementPassword(new String(managementPassword.getPassword()));
        settings.setDeployMode(cliMode.isSelected() ? DeployMode.CLI : DeployMode.DIRECTORY);
    }

    private int parsePort(String value, String label) {
        try {
            int port = Integer.parseInt(value.trim());
            if (port < 1 || port > 65535) {
                UiUtils.error(this, label + " は 1〜65535 で入力してください。");
                return -1;
            }
            return port;
        } catch (NumberFormatException e) {
            UiUtils.error(this, label + " は数値で入力してください。");
            return -1;
        }
    }
}
