module pe.edu.uni.fiee.prestamosequiposredgrupo5 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.microsoft.sqlserver.jdbc;

    opens pe.edu.uni.fiee.prestamosequiposredgrupo5 to javafx.fxml;
    opens pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios to javafx.fxml;
    opens pe.edu.uni.fiee.prestamosequiposredgrupo5.controller to javafx.fxml;

    exports pe.edu.uni.fiee.prestamosequiposredgrupo5;
}
