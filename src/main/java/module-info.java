
module pe.edu.uni.fiee.prestamosequiposredgrupo5 {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens pe.edu.uni.fiee.prestamosequiposredgrupo5
            to javafx.fxml;

    opens pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios
            to javafx.fxml;

    opens pe.edu.uni.fiee.prestamosequiposredgrupo5.controller
            to javafx.fxml;

    opens pe.edu.uni.fiee.prestamosequiposredgrupo5.model
            to javafx.base;

    exports pe.edu.uni.fiee.prestamosequiposredgrupo5;
    exports pe.edu.uni.fiee.prestamosequiposredgrupo5.controller;
    exports pe.edu.uni.fiee.prestamosequiposredgrupo5.model;
}
