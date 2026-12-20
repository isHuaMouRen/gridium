package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * Draws text using the content mode selected by its constructor. Content setters update that mode
 * without switching between plain, formatted, wrapped, and backdrop text.
 */
public class Text extends FrameworkElement<Text> {
	private Font font;
	private final ContentType contentType;
	private @Nullable String string;
	private @Nullable FormattedCharSequence formattedCharSequence;
	private @Nullable Component component;
	private @Nullable FormattedText formattedText;
	private int wrapWidth;
	private int backdropWidth;
	private int color;
	private boolean drawShadow;

	public Text(Font font, @Nullable String string, int color) {
		this(font, ContentType.STRING, string, null, null, null, 0, 0, color, true);
	}

	public Text(Font font, @Nullable String string, int color, boolean drawShadow) {
		this(font, ContentType.STRING, string, null, null, null, 0, 0, color, drawShadow);
	}

	public Text(Font font, FormattedCharSequence formattedCharSequence, int color) {
		this(font, ContentType.FORMATTED_CHAR_SEQUENCE, null,
				Objects.requireNonNull(formattedCharSequence, "formattedCharSequence"), null, null, 0, 0, color, true);
	}

	public Text(Font font, FormattedCharSequence formattedCharSequence, int color, boolean drawShadow) {
		this(font, ContentType.FORMATTED_CHAR_SEQUENCE, null,
				Objects.requireNonNull(formattedCharSequence, "formattedCharSequence"), null, null, 0, 0, color, drawShadow);
	}

	public Text(Font font, Component component, int color) {
		this(font, ContentType.COMPONENT, null, null, Objects.requireNonNull(component, "component"), null, 0, 0, color, true);
	}

	public Text(Font font, Component component, int color, boolean drawShadow) {
		this(font, ContentType.COMPONENT, null, null, Objects.requireNonNull(component, "component"), null, 0, 0, color, drawShadow);
	}

	public Text(Font font, Component component, int backdropWidth, int color) {
		this(
				font,
				ContentType.BACKDROP,
				null,
				null,
				Objects.requireNonNull(component, "component"),
				null,
				0,
				requireBackdropWidth(backdropWidth),
				color,
				true
		);
	}

	public Text(Font font, FormattedText formattedText, int wrapWidth, int color) {
		this(font, formattedText, wrapWidth, color, true);
	}

	public Text(Font font, FormattedText formattedText, int wrapWidth, int color, boolean drawShadow) {
		this(
				font,
				ContentType.WRAPPED,
				null,
				null,
				null,
				Objects.requireNonNull(formattedText, "formattedText"),
				requireWrapWidth(wrapWidth),
				0,
				color,
				drawShadow
		);
	}

	private Text(
			Font font,
			ContentType contentType,
			@Nullable String string,
			@Nullable FormattedCharSequence formattedCharSequence,
			@Nullable Component component,
			@Nullable FormattedText formattedText,
			int wrapWidth,
			int backdropWidth,
			int color,
			boolean drawShadow
	) {
		this.font = Objects.requireNonNull(font, "font");
		this.contentType = Objects.requireNonNull(contentType, "contentType");
		this.string = string;
		this.formattedCharSequence = formattedCharSequence;
		this.component = component;
		this.formattedText = formattedText;
		this.wrapWidth = wrapWidth;
		this.backdropWidth = backdropWidth;
		this.color = color;
		this.drawShadow = drawShadow;
	}

	public Font getFont() {
		return font;
	}

	public Text setFont(Font font) {
		this.font = Objects.requireNonNull(font, "font");
		return this;
	}

	public Component getComponent() {
		return Objects.requireNonNull(component, "Text content is not a Component");
	}

	public Text setComponent(Component component) {
		requireContentType(ContentType.COMPONENT, ContentType.BACKDROP);
		this.component = Objects.requireNonNull(component, "component");
		return this;
	}

	public @Nullable String getString() {
		return string;
	}

	public Text setString(@Nullable String string) {
		requireContentType(ContentType.STRING);
		this.string = string;
		return this;
	}

	public FormattedCharSequence getFormattedCharSequence() {
		return Objects.requireNonNull(formattedCharSequence, "Text content is not a FormattedCharSequence");
	}

	public Text setFormattedCharSequence(FormattedCharSequence formattedCharSequence) {
		requireContentType(ContentType.FORMATTED_CHAR_SEQUENCE);
		this.formattedCharSequence = Objects.requireNonNull(
				formattedCharSequence,
				"formattedCharSequence"
		);
		return this;
	}

	public FormattedText getFormattedText() {
		return Objects.requireNonNull(formattedText, "Text content is not FormattedText for word wrapping");
	}

	public Text setFormattedText(FormattedText formattedText) {
		requireContentType(ContentType.WRAPPED);
		this.formattedText = Objects.requireNonNull(formattedText, "formattedText");
		return this;
	}

	public int getWrapWidth() {
		return wrapWidth;
	}

	public Text setWrapWidth(int wrapWidth) {
		requireContentType(ContentType.WRAPPED);
		this.wrapWidth = requireWrapWidth(wrapWidth);
		return this;
	}

	public int getBackdropWidth() {
		return backdropWidth;
	}

	public Text setBackdropWidth(int backdropWidth) {
		requireContentType(ContentType.BACKDROP);
		this.backdropWidth = requireBackdropWidth(backdropWidth);
		return this;
	}

	public int getColor() {
		return color;
	}

	public Text setColor(int color) {
		this.color = color;
		return this;
	}

	public boolean drawsShadow() {
		return drawShadow;
	}

	public boolean isDrawShadow() {
		return drawShadow;
	}

	public Text setDrawShadow(boolean drawShadow) {
		this.drawShadow = drawShadow;
		return this;
	}

	@Override
	protected Text self() {
		return this;
	}

	@Override
	protected Size measureContent(Size availableSize) {
		return switch (contentType) {
			case STRING -> new Size(string == null ? 0 : font.width(string),
					string == null ? 0 : font.lineHeight);
			case FORMATTED_CHAR_SEQUENCE -> new Size(font.width(getFormattedCharSequence()), font.lineHeight);
			case COMPONENT -> new Size(font.width(getComponent()), font.lineHeight);
			case WRAPPED -> new Size(wrapWidth, font.wordWrapHeight(getFormattedText(), wrapWidth));
			case BACKDROP -> new Size(backdropWidth + 4.0, 13.0);
		};
	}

	@Override
	protected void renderOverride(GridRenderer renderer) {
		switch (contentType) {
			case STRING -> renderer.render(this, string);
			case FORMATTED_CHAR_SEQUENCE -> renderer.render(this, getFormattedCharSequence());
			case COMPONENT -> renderer.render(this, getComponent());
			case WRAPPED -> renderer.renderWrapped(this, getFormattedText());
			case BACKDROP -> renderer.renderWithBackdrop(this, getComponent());
		}
	}

	private static int requireWrapWidth(int wrapWidth) {
		if (wrapWidth < 0) {
			throw new IllegalArgumentException("wrapWidth must be non-negative");
		}
		return wrapWidth;
	}

	private static int requireBackdropWidth(int backdropWidth) {
		if (backdropWidth < 0) {
			throw new IllegalArgumentException("backdropWidth must be non-negative");
		}
		return backdropWidth;
	}

	private void requireContentType(ContentType... supportedTypes) {
		for (ContentType supportedType : supportedTypes) {
			if (contentType == supportedType) {
				return;
			}
		}
		throw new IllegalStateException("This property is not available for the text's content type");
	}

	private enum ContentType {
		STRING,
		FORMATTED_CHAR_SEQUENCE,
		COMPONENT,
		WRAPPED,
		BACKDROP
	}
}
