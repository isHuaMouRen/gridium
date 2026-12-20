package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.resources.Identifier;

import java.util.Objects;

/**
 * Renders Minecraft's book model into a layout-sized viewport, preserving native scale,
 * openness, and page-flip parameters. The scale is in native model units, not pixels.
 */
public class BookPreview extends FrameworkElement<BookPreview> {
	private BookModel bookModel;
	private Identifier texture;
	private double width;
	private double height;
	private float scale;
	private float open;
	private float flip;

	public BookPreview(
			BookModel bookModel,
			Identifier texture,
			double width,
			double height,
			float scale,
			float open,
			float flip
	) {
		this.bookModel = Objects.requireNonNull(bookModel, "bookModel");
		this.texture = Objects.requireNonNull(texture, "texture");
		Size viewportSize = new Size(width, height);
		this.width = viewportSize.getWidth();
		this.height = viewportSize.getHeight();
		this.scale = requireFinite(scale, "scale");
		this.open = requireFinite(open, "open");
		this.flip = requireFinite(flip, "flip");
	}

	public BookModel getBookModel() {
		return bookModel;
	}

	public BookPreview setBookModel(BookModel bookModel) {
		this.bookModel = Objects.requireNonNull(bookModel, "bookModel");
		return this;
	}

	public Identifier getTexture() {
		return texture;
	}

	public BookPreview setTexture(Identifier texture) {
		this.texture = Objects.requireNonNull(texture, "texture");
		return this;
	}

	public double getWidth() {
		return width;
	}

	public BookPreview setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public BookPreview setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	public float getScale() {
		return scale;
	}

	public BookPreview setScale(float scale) {
		this.scale = requireFinite(scale, "scale");
		return this;
	}

	public float getOpen() {
		return open;
	}

	public BookPreview setOpen(float open) {
		this.open = requireFinite(open, "open");
		return this;
	}

	public float getFlip() {
		return flip;
	}

	public BookPreview setFlip(float flip) {
		this.flip = requireFinite(flip, "flip");
		return this;
	}

	@Override
	protected BookPreview self() {
		return this;
	}

	@Override
	protected Size measureContent(Size availableSize) {
		return new Size(width, height);
	}

	@Override
	protected void renderOverride(GridRenderer renderer) {
		renderer.render(this);
	}

	private static float requireFinite(float value, String name) {
		if (!Float.isFinite(value)) {
			throw new IllegalArgumentException(name + " must be finite");
		}
		return value;
	}
}
