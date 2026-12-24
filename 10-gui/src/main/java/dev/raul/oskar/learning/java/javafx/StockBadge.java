package dev.raul.oskar.learning.java.javafx;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.IntegerPropertyBase;
import javafx.css.PseudoClass;
import javafx.scene.control.Label;

/** Un control propio: enseña las existencias y se pone en estado {@code :low} cuando quedan pocas. El color lo decide el CSS. */
public final class StockBadge extends Label {

    private static final PseudoClass LOW = PseudoClass.getPseudoClass("low");
    private static final int LIMIT = 5;

    private final IntegerProperty stock = new IntegerPropertyBase() {
        @Override
        protected void invalidated() { // más barato que un listener: no crea otro objeto por control
            setText(get() + " uds.");
            pseudoClassStateChanged(LOW, get() < LIMIT);
        }

        @Override
        public Object getBean() {
            return StockBadge.this;
        }

        @Override
        public String getName() {
            return "stock";
        }
    };

    public StockBadge(int stock) {
        getStyleClass().add("stock-badge");
        this.stock.set(stock);
    }

    /** El trío de una propiedad JavaFX: getter, setter y la propiedad en sí. FXML y los bindings cuentan con él. */
    public int getStock() {
        return stock.get();
    }

    public void setStock(int newStock) {
        stock.set(newStock);
    }

    public IntegerProperty stockProperty() {
        return stock;
    }
}
