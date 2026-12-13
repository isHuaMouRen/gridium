package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;

public class HorizontalLine extends FrameworkElement<HorizontalLine> {
	private double length;
	private int color;

	public HorizontalLine(double length, int color) {
		this.length = new Size(length, 0.0).getWidth();
		this.color = color;
	}

	public double getLength() {
		return length;
	}

	public HorizontalLine setLength(double length) {
		this.length = new Size(length, 0.0).getWidth();
		return this;
	}

	public int getColor() {
		return color;
	}

	public HorizontalLine setColor(int color) {
		this.color = color;
		return this;
	}

	@Override
	protected HorizontalLine self() {
		return this;
	}

	@Override
	protected Size measureContent(Size availableSize) {
		return new Size(length, 1.0);
	}

	@Override
	protected void renderOverride(GridRenderer renderer) {
		renderer.render(this);
	}
}
