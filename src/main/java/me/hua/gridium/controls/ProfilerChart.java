package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import net.minecraft.util.profiling.ResultField;

import java.util.List;
import java.util.Objects;

public class ProfilerChart extends FrameworkElement<ProfilerChart> {
	private List<ResultField> chartData;
	private double width;
	private double height;

	public ProfilerChart(List<ResultField> chartData, double width, double height) {
		this.chartData = List.copyOf(Objects.requireNonNull(chartData, "chartData"));
		Size viewportSize = new Size(width, height);
		this.width = viewportSize.getWidth();
		this.height = viewportSize.getHeight();
	}

	public List<ResultField> getChartData() {
		return chartData;
	}

	public ProfilerChart setChartData(List<ResultField> chartData) {
		this.chartData = List.copyOf(Objects.requireNonNull(chartData, "chartData"));
		return this;
	}

	public double getWidth() {
		return width;
	}

	public ProfilerChart setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public ProfilerChart setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	@Override
	protected ProfilerChart self() {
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
