package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;

public class TextHighlight extends FrameworkElement<TextHighlight> {
	private double width;
	private double height;
	private boolean invertText;

	public TextHighlight(double width, double height, boolean invertText) {
		Size size = new Size(width, height);
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.invertText = invertText;
	}

	public double getWidth() {
		return width;
	}

	public TextHighlight setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public TextHighlight setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	public boolean invertsText() {
		return invertText;
	}

	public boolean isInvertText() {
		return invertText;
	}

	public TextHighlight setInvertText(boolean invertText) {
		this.invertText = invertText;
		return this;
	}

	@Override
	protected TextHighlight self() {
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
}
