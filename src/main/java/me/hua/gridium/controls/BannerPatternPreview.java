package me.hua.gridium.controls;

import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

import java.util.Objects;

public class BannerPatternPreview extends FrameworkElement<BannerPatternPreview> {
	private BannerFlagModel flagModel;
	private DyeColor baseColor;
	private BannerPatternLayers patterns;
	private double width;
	private double height;

	public BannerPatternPreview(
			BannerFlagModel flagModel,
			DyeColor baseColor,
			BannerPatternLayers patterns,
			double width,
			double height
	) {
		this.flagModel = Objects.requireNonNull(flagModel, "flagModel");
		this.baseColor = Objects.requireNonNull(baseColor, "baseColor");
		this.patterns = Objects.requireNonNull(patterns, "patterns");
		Size viewportSize = new Size(width, height);
		this.width = viewportSize.getWidth();
		this.height = viewportSize.getHeight();
	}

	public BannerFlagModel getFlagModel() {
		return flagModel;
	}

	public BannerPatternPreview setFlagModel(BannerFlagModel flagModel) {
		this.flagModel = Objects.requireNonNull(flagModel, "flagModel");
		return this;
	}

	public DyeColor getBaseColor() {
		return baseColor;
	}

	public BannerPatternPreview setBaseColor(DyeColor baseColor) {
		this.baseColor = Objects.requireNonNull(baseColor, "baseColor");
		return this;
	}

	public BannerPatternLayers getPatterns() {
		return patterns;
	}

	public BannerPatternPreview setPatterns(BannerPatternLayers patterns) {
		this.patterns = Objects.requireNonNull(patterns, "patterns");
		return this;
	}

	public double getWidth() {
		return width;
	}

	public BannerPatternPreview setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public BannerPatternPreview setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	@Override
	protected BannerPatternPreview self() {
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
