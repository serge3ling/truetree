package tk.d4097.truetree.ui.swing;

import tk.d4097.truetree.keep.ask.Answer;
import tk.d4097.truetree.keep.ask.AnswerGridModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AnswerGrid {
  private final JTable table = new JTable();
  private final JScrollPane scrollPane = new JScrollPane(table);
  private boolean made = false;
  private AnswerGridModel gridModel;
  private JPopupMenu popMenu = new JPopupMenu();

  public Component topComponent() {
    make();
    return scrollPane;
  }

  private void make() {
    if (made) {
      return;
    }

    made = true;

    JMenuItem editItem = new JMenuItem("Edit");
    popMenu.add(editItem);
    KeyStroke popMenuKey = KeyStroke.getKeyStroke(KeyEvent.VK_F10, InputEvent.SHIFT_DOWN_MASK);
    String showPopMenuName = "showPopMenu";
    table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
        .put(popMenuKey, showPopMenuName);

    table.getActionMap().put(showPopMenuName, new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        int row = table.getSelectedRow();

        if (row < 0) {
          row = table.getSelectionModel().getLeadSelectionIndex();
        }

        if ((row < 0) || (row >= table.getRowCount())) {
          return;
        }

        table.setRowSelectionInterval(row, row);
        Rectangle rowRect = table.getCellRect(row, 0, true);
        table.scrollRectToVisible(rowRect);
        int x = rowRect.x + 8;
        int y = rowRect.y + rowRect.height / 2;
        popMenu.show(table, x, y);
      }
    });

    table.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        showPopup(e);
      }

      @Override
      public void mouseReleased(MouseEvent e) {
        showPopup(e);
      }

      private void showPopup(MouseEvent e) {
        if (!e.isPopupTrigger()) {
          return;
        }

        int row = table.rowAtPoint(e.getPoint());

        if (row < 0) {
          return;
        }

        table.setRowSelectionInterval(row, row);
        int modelRow = table.convertRowIndexToModel(row);
        System.out.println("table showPopup modelRow: " + modelRow);
        popMenu.show(table, e.getX(), e.getY());
      }
    });

    editItem.addActionListener(e -> {
      int row = table.getSelectedRow();

      if (row < 0) {
        return;
      }

      int modelRow = table.convertRowIndexToModel(row);
      System.out.println("editItem actionListener modelRow: " + modelRow);
    });
  }

  public AnswerGridModel gridModel() {
    return gridModel;
  }

  public synchronized void writeModel(Answer answer) {
    gridModel = new AnswerGridModel(answer);
    table.setModel(gridModel);
  }
}
