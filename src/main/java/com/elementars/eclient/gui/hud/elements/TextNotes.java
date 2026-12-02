package com.elementars.eclient.gui.hud.elements;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class TextNotes extends JFrame {
   JPanel jp = new JPanel();
   JLabel jl = new JLabel();
   JTextField jt = new JTextField(30);
   JButton jb = new JButton("Set Text");

   public TextNotes() {
      this.setTitle("TextNotes");
      this.setVisible(true);
      this.setSize(400, 200);
      this.setDefaultCloseOperation(1);
      this.jp.add(this.jt);
      this.jt.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent e) {
            String input = TextNotes.this.jt.getText();
            TextNotes.this.jl.setText(input);
         }
      });
      this.jp.add(this.jb);
      this.jb.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent e) {
            String input = TextNotes.this.jt.getText();
            StickyNotes.processText(input);
         }
      });
      this.jp.add(this.jl);
      this.add(this.jp);
   }

   public static void initTextBox() {
      new TextNotes();
   }
}
