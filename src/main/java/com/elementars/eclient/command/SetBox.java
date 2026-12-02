package com.elementars.eclient.command;

import com.elementars.eclient.config.Value;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class SetBox extends JFrame {
   JPanel jp = new JPanel();
   JLabel jl = new JLabel();
   JTextField jt = new JTextField(30);
   JButton jb = new JButton("Set");
   Value<String> setting;

   public SetBox(final Value<String> setting) {
      this.setting = setting;
      this.setTitle("Setting");
      this.setVisible(true);
      this.setSize(400, 200);
      this.setDefaultCloseOperation(1);
      this.jp.add(this.jt);
      this.jt.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent e) {
            String input = SetBox.this.jt.getText();
            SetBox.this.jl.setText(input);
         }
      });
      this.jp.add(this.jb);
      this.jb.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent e) {
            String input = SetBox.this.jt.getText();
            setting.setValue(input);
         }
      });
      this.jp.add(this.jl);
      this.add(this.jp);
   }

   public static void initTextBox(Value<String> setting) {
      new SetBox(setting);
   }
}
