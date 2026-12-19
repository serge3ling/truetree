package tk.d4097.truetree.ui.swing;

import tk.d4097.truetree.Cfg;
import tk.d4097.truetree.keep.Keep;
import tk.d4097.truetree.keep.ask.Answer;
import tk.d4097.truetree.keep.ask.AnswerGridModel;
import tk.d4097.truetree.keep.ask.Ask;
import tk.d4097.truetree.text.StringKeyValArgs;
import tk.d4097.truetree.text.StringsToAsk;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collection;
import java.util.List;

public class MainSwingWnd implements Runnable {
  private final Cfg cfg;
  private final Keep keep;
  private final AnswerGrid answerGrid = new AnswerGrid();
  //private AnswerGridModel gridModel = new AnswerGridModel(new Answer());
  private JFrame frame;
  private final JPanel panel = new JPanel(new BorderLayout(5, 5));
  private final JTextArea txtArea = new JTextArea(3, 90);
  private final JScrollPane txtScrollPane = new JScrollPane(txtArea);
  private final JButton seekBtn = new JButton("Seek");
  private final JButton refreshBtn = new JButton("Refresh");
  private final JButton saveGridBtn = new JButton("Save Grid");
  private final JButton hintBtn = new JButton("Hints");
  //private final JTable table = new JTable();
  //private final JScrollPane tableScrollPane = new JScrollPane(table);
  private HintsWnd hintsWnd;

  public MainSwingWnd(Cfg cfg, Keep keep) {
    this.cfg = cfg;
    this.keep = keep;
  }

  public void go() throws Exception {
    String topDirName = "(unknown)";

    try {
      topDirName = cfg.topDir();
    } catch (Exception ignored) {
    }

    frame = new JFrame("TrueTree @ " + topDirName);
    hintsWnd = new HintsWnd(frame);
    seekBtn.addActionListener(new SeekBtnListener());
    refreshBtn.addActionListener(new RefreshBtnListener());
    saveGridBtn.addActionListener(new SaveGridBtnListener());
    hintBtn.addActionListener(new HintBtnListener());

    panel.setLayout(new BoxLayout(panel, BoxLayout.PAGE_AXIS));
    panel.add(txtScrollPane);
    panel.add(seekBtn);
    panel.add(refreshBtn);
    panel.add(saveGridBtn);
    panel.add(hintBtn);
    panel.add(answerGrid.topComponent()/*tableScrollPane*/);

    frame.setContentPane(panel);
    frame.setSize(640, 480);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setLocationByPlatform(true);

    SwingUtilities.invokeLater(this);
  }

  @Override
  public void run() {
    frame.setVisible(true);
  }

  class SeekBtnListener implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent event) {
      String askStr = txtArea.getText();
      StringKeyValArgs stringKeyValArgs = new StringKeyValArgs(askStr);
      List<String> likenessStrings = stringKeyValArgs.split();
      StringsToAsk stringsToAsk = new StringsToAsk();
      Ask ask = stringsToAsk.makeAsk(likenessStrings, keep);

      try {
        Answer answer = ask.find();
        answerGrid.writeModel(answer);/*gridModel = new AnswerGridModel(answer);
        table.setModel(gridModel);*/
      } catch (Exception ignored) {
      }
    }
  }

  class RefreshBtnListener implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent event) {
      try {
        keep.go();
        answerGrid.writeModel(new Answer());/*gridModel = new AnswerGridModel(new Answer());
        table.setModel(gridModel);*/
      } catch (Exception ignored) {
      }
    }
  }

  class SaveGridBtnListener implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent event) {
      Collection<String> colNames;
      String[][] array;

      try {
        AnswerGridModel gridModel = answerGrid.gridModel();
        colNames = gridModel.getColNames();
        array = gridModel.getArray();
      } catch (Exception e) {
        JOptionPane.showMessageDialog(
            frame, "Could not have the grid ready.",
            "Grid Error", JOptionPane.ERROR_MESSAGE);

        return;
      }

      GridFile gridFile = new GridFile(cfg, colNames, array);

      try {
        gridFile.save();
        JOptionPane.showMessageDialog(frame, "Saved.",
            "Save", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception e) {
        JOptionPane.showMessageDialog(
            frame,
            "Could not save the grid.\n"
                + e.getMessage(),
            "Save Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  class HintBtnListener implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent event) {
      hintsWnd.setVisible(true);
    }
  }
}
