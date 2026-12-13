package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;

public class GradientRectangle extends FrameworkElement<GradientRectangle> {
	private double width;
	private double height;
	private int firstColor;
	private int secondColor;

	public GradientRectangle(double width, double height, int firstColor, int secondColor) {
		Size size = new Size(width, height);
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.firstColor = firstColor;
		this.secondColor = secondColor;
	}

	public double getWidth() {
		return width;
	}

	public GradientRectangle setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public GradientRectangle setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	public int getFirstColor() {
		return firstColor;
	}

	public GradientRectangle setFirstColor(int firstColor) {
		this.firstColor = firstColor;
		return this;
	}

	public int getSecondColor() {
		return secondColor;
	}

	public GradientRectangle setSecondColor(int secondColor) {
		this.secondColor = secondColor;
		return this;
	}

	@Override
	protected GradientRectangle self() {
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
