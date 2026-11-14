package com.eap.management.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

import com.eap.management.process.JvmDumpService;
import com.eap.management.process.JvmDumpType;

public class JvmDumpDialog extends JDialog {
    private final String projectName;
    private final String timestamp;
    private final Map<JvmDumpType, JCheckBox> checks = new EnumMap<>(JvmDumpType.class);
    private final Map<JvmDumpType, JLabel> fileLabels = new EnumMap<>(JvmDumpType.class);
    private boolean accepted;

    public JvmDumpDialog(JFrame owner, long pid, Path outputDir, String deployedProjectName) {
        super(owner, "JVM ログを出力", true);
        setLayout(new BorderLayout(8, 8));
        this.projectName = JvmDumpService.sanitizeName(deployedProjectName);
        this.timestamp = JvmDumpService.newTimestamp();

        checks.put(JvmDumpType.THREAD_DUMP, new JCheckBox(JvmDumpType.THREAD_DUMP.label(), true));
        checks.put(JvmDumpType.HEAP_HISTOGRAM, new JCheckBox(JvmDumpType.HEAP_HISTOGRAM.label(), true));
        checks.put(JvmDumpType.HEAP_DUMP, new JCheckBox(JvmDumpType.HEAP_DUMP.label(), false));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints gbc = UiUtils.formConstraints();
        UiUtils.addFormRow(form, gbc, 0, "対象 PID", new JLabel(Long.toString(pid)));
        UiUtils.addFormRow(form, gbc, 1, "出力先", new JLabel(outputDir.toAbsolutePath().toString()));

        int row = 2;
        boolean first = true;
        for (JvmDumpType type : JvmDumpType.values()) {
            JCheckBox check = checks.get(type);
            JLabel fileLabel = new JLabel();
            fileLabel.setForeground(UIManager.getColor("Label.disabledForeground"));
            fileLabels.put(type, fileLabel);
            check.addActionListener(e -> refreshFileNames());
            JPanel rowPanel = new JPanel(new BorderLayout(8, 0));
            rowPanel.add(check, BorderLayout.WEST);
            rowPanel.add(fileLabel, BorderLayout.CENTER);
            UiUtils.addFormRow(form, gbc, row++, first ? "出力するログ" : "", rowPanel);
            first = false;
        }
        refreshFileNames();

        JLabel note = new JLabel("ヒープダンプはサイズが大きくなることがあります");
        note.setForeground(UIManager.getColor("Label.disabledForeground"));
        gbc.gridy = row;
        gbc.gridx = 1;
        form.add(note, gbc);

        JButton ok = new JButton("出力");
        JButton cancel = new JButton("キャンセル");
        ok.addActionListener(e -> {
            if (selectedTypes().isEmpty()) {
                UiUtils.error(this, "出力するログを1つ以上選択してください。");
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
        setSize(720, 340);
        setLocationRelativeTo(owner);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String timestamp() {
        return timestamp;
    }

    public Set<JvmDumpType> selectedTypes() {
        EnumSet<JvmDumpType> types = EnumSet.noneOf(JvmDumpType.class);
        for (Map.Entry<JvmDumpType, JCheckBox> entry : checks.entrySet()) {
            if (entry.getValue().isSelected()) {
                types.add(entry.getKey());
            }
        }
        return types;
    }

    private void refreshFileNames() {
        for (JvmDumpType type : JvmDumpType.values()) {
            JCheckBox check = checks.get(type);
            JLabel label = fileLabels.get(type);
            if (check.isSelected()) {
                label.setText(JvmDumpService.fileName(projectName, type, timestamp));
            } else {
                label.setText("（未選択）");
            }
        }
    }
}
