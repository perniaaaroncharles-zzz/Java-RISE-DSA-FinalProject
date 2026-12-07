import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

// This responds to actions made on an item card.
final class CardMouseHandler extends MouseAdapter {
    private final App app;
    private final JPanel card;
    private final String itemId;

    CardMouseHandler(App app, JPanel card, String itemId) {
        this.app = app;
        this.card = card;
        this.itemId = itemId;
    }

    // Opens the selected item's details.
    @Override
    public void mouseClicked(MouseEvent event) {
        app.showItemDetails(itemId);
    }

    // Gives the card a raised border when the pointer enters.
    @Override
    public void mouseEntered(MouseEvent event) {
        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(App.TEAL, 16),
            BorderFactory.createEmptyBorder(10, 12, 10, 10)
        ));
    }

    // Restores the card border when the pointer leaves.
    @Override
    public void mouseExited(MouseEvent event) {
        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(223, 233, 236), 16),
            BorderFactory.createEmptyBorder(10, 12, 10, 10)
        ));
    }
}
