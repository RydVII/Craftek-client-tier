package view.component;

import util.Format;
import java.time.LocalDate;
import javax.swing.JTextField;

/** Isian tanggal berformat dd-MM-yyyy. Validasi dilakukan oleh controller lewat Validator.date(). */
public class DateField extends JTextField {

    public DateField() {
        setToolTipText("Format: dd-MM-yyyy, contoh " + Format.date(LocalDate.now()));
        setDate(LocalDate.now());
    }

    public void setDate(LocalDate date) {
        setText(date == null ? "" : Format.date(date));
    }
}
