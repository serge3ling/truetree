package tk.d4097.truetree.keep.ask;

import tk.d4097.truetree.keep.Lst;
import tk.d4097.truetree.keep.Rec;

import javax.swing.table.AbstractTableModel;
import java.util.*;

public class AnswerGridModel extends AbstractTableModel {
  private final Answer answer;
  private final Set<String> colNames = new HashSet<>();
  private final String lstPathColName = "List Path";
  private final String lstNameColName = "List Name";
  private final List<String> extraColNames = List.of(lstPathColName, lstNameColName);
  private final List<String> allColNames = new ArrayList<>();
  private boolean made;
  private int colCnt;
  private int rowCnt;
  private String[][] array = new String[0][0];

  public AnswerGridModel(Answer answer) {
    this.answer = answer;
  }

  @Override
  public int getRowCount() {
    make();
    return rowCnt;
  }

  @Override
  public int getColumnCount() {
    make();
    return colCnt;
  }

  @Override
  public Object getValueAt(int rowIndex, int columnIndex) {
    make();
    return array[rowIndex][columnIndex];
  }

  public String[][] getArray() throws Exception {
    make();
    return array;
  }

  @Override
  public String getColumnName(int columnIndex) {
    make();
    return allColNames.get(columnIndex);
  }

  private void make() {
    if (made) {
      return;
    }

    made = true;

    Iterator<AnswerRec> step1Iterator = answer.iterator();

    while (step1Iterator.hasNext()) {
      rowCnt++;
      AnswerRec answerRec = step1Iterator.next();
      //Lst lst = answerRec.getLst();
      Rec rec = answerRec.getRec();
      Set<String> fieldNames = rec.fieldNames();
      colNames.addAll(fieldNames);
    }

    array = new String[rowCnt][colNames.size() + extraColNames.size()];

    Iterator<AnswerRec> step2Iterator = answer.iterator();
    int rowIndex = 0;

    while (step2Iterator.hasNext()) {
      AnswerRec answerRec = step2Iterator.next();
      Lst lst = answerRec.getLst();
      String lstPath = lst.getPath();
      String lstName = getLstName(lst);
      Rec rec = answerRec.getRec();
      int colIndex = 0;

      for (String colName : colNames) {
        array[rowIndex][colIndex] = getVal(rec, colName);
        colIndex++;
      }

      int rowLength = array[rowIndex].length;
      array[rowIndex][rowLength - 2] = lstPath;
      array[rowIndex][rowLength - 1] = lstName;
      rowIndex++;
    }

    allColNames.addAll(colNames);
    allColNames.addAll(extraColNames);
    colCnt = allColNames.size();
  }

  private String getLstName(Lst lst) {
    if (lst.hasName()) {
      try {
        return lst.name();
      } catch (Exception ignored) {}
    }

    return "";
  }

  private String getVal(Rec rec, String colName) {
    if (rec.hasField(colName)) {
      try {
        return rec.get(colName);
      } catch (Exception ignored) {}
    }

    return "";
  }

  public Collection<String> getColNames() {
    make();
    return allColNames;
  }
}
