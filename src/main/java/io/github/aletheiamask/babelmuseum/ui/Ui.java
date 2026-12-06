package io.github.aletheiamask.babelmuseum.ui;

import io.github.aletheiamask.babelmuseum.world.Layout;
import java.time.Duration;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;

/** Chat building blocks shared by every room. */
public final class Ui {

    public static final TextColor GOLD = TextColor.color(0xE8B44A);
    public static final TextColor INK = TextColor.color(0xD8D2C4);

    private static final ClickCallback.Options CLICKS = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .lifetime(Duration.ofMinutes(30))
            .build();

    private Ui() {
    }

    /** "บรรณารักษ์: ..." style line. */
    public static Component say(String who, String text) {
        return Component.text(who + ": ", GOLD).append(Component.text(text, INK));
    }

    public static Component title(String text) {
        return Component.text(text, GOLD, TextDecoration.BOLD);
    }

    public static Component button(String label, String hover, Consumer<Player> action) {
        return Component.text("[" + label + "]", NamedTextColor.AQUA)
                .hoverEvent(HoverEvent.showText(Component.text(hover)))
                .clickEvent(ClickEvent.callback(audience -> {
                    if (audience instanceof Player p) {
                        action.accept(p);
                    }
                }, CLICKS));
    }

    /** A pattern drawn as rows of coloured squares, cell 0 top-left. */
    public static Component grid(int pattern, int width) {
        TextComponent.Builder out = Component.text();
        for (int row = 0; row < width; row++) {
            if (row > 0) {
                out.append(Component.newline());
            }
            out.append(Component.text("  "));
            for (int col = 0; col < width; col++) {
                out.append(square(Layout.bit(pattern, row * width + col)));
            }
        }
        return out.build();
    }

    public static Component square(boolean black) {
        return Component.text("■", black ? NamedTextColor.DARK_GRAY : NamedTextColor.WHITE);
    }
}
