package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;

public class VerticalLine extends FrameworkElement<VerticalLine> {
	private double length;
	private int color;

	public VerticalLine(double length, int color) {
		this.length = new Size(0.0, length).getHeight();
		this.color = color;
	}

	public double getLength() {
		return length;
	}

	public VerticalLine setLength(double length) {
		this.length = new Size(0.0, length).getHeight();
		return this;
	}

	public int getColor() {
		return color;
	}

	public VerticalLine setColor(int color) {
		this.color = color;
		return this;
	}

	@Override
	protected VerticalLine self() {
		return this;
	}

	@Override
	protected Size measureContent(Size availableSize) {
		return new Size(1.0, length);
	}

	@Override
	protected void renderOverride(GridRenderer renderer) {
		renderer.render(this);
	}
}
