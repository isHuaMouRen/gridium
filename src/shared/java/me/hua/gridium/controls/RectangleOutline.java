package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;

public class RectangleOutline extends FrameworkElement<RectangleOutline> {
	private double width;
	private double height;
	private int color;

	public RectangleOutline(double width, double height, int color) {
		Size size = new Size(width, height);
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.color = color;
	}

	public double getWidth() {
		return width;
	}

	public RectangleOutline setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public RectangleOutline setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	public int getColor() {
		return color;
	}

	public RectangleOutline setColor(int color) {
		this.color = color;
		return this;
	}

	@Override
	protected RectangleOutline self() {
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
