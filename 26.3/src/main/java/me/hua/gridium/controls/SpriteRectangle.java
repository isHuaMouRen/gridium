package me.hua.gridium.controls;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * Draws a GUI sprite. Its constructor selects the sprite source and rendering mode; setters update
 * properties of that mode without switching sources or modes.
 */
public class SpriteRectangle extends FrameworkElement<SpriteRectangle> {
	private RenderPipeline renderPipeline;
	private @Nullable Identifier spriteId;
	private @Nullable TextureAtlasSprite sprite;
	private double width;
	private double height;
	private int color;
	private @Nullable Float alpha;
	private @Nullable SourceRegion sourceRegion;
	private final SourceMode sourceMode;

	public SpriteRectangle(RenderPipeline renderPipeline, Identifier spriteId, double width, double height) {
		this(renderPipeline, spriteId, width, height, -1, null, null);
	}

	public SpriteRectangle(
			RenderPipeline renderPipeline,
			Identifier spriteId,
			double width,
			double height,
			int color
	) {
		this(renderPipeline, spriteId, width, height, color, null, null);
	}

	public SpriteRectangle(
			RenderPipeline renderPipeline,
			Identifier spriteId,
			double width,
			double height,
			float alpha
	) {
		this(renderPipeline, spriteId, width, height, -1, requireAlpha(alpha), null);
	}

	public SpriteRectangle(
			RenderPipeline renderPipeline,
			Identifier spriteId,
			double width,
			double height,
			int spriteWidth,
			int spriteHeight,
			int sourceX,
			int sourceY,
			int sourceWidth,
			int sourceHeight
	) {
		this(
				renderPipeline,
				spriteId,
				width,
				height,
				-1,
				null,
				new SourceRegion(spriteWidth, spriteHeight, sourceX, sourceY, sourceWidth, sourceHeight)
		);
	}

	public SpriteRectangle(
			RenderPipeline renderPipeline,
			Identifier spriteId,
			double width,
			double height,
			int spriteWidth,
			int spriteHeight,
			int sourceX,
			int sourceY,
			int sourceWidth,
			int sourceHeight,
			int color
	) {
		this(
				renderPipeline,
				spriteId,
				width,
				height,
				color,
				null,
				new SourceRegion(spriteWidth, spriteHeight, sourceX, sourceY, sourceWidth, sourceHeight)
		);
	}

	public SpriteRectangle(
			RenderPipeline renderPipeline,
			TextureAtlasSprite sprite,
			double width,
			double height
	) {
		this(renderPipeline, sprite, width, height, -1);
	}

	public SpriteRectangle(
			RenderPipeline renderPipeline,
			TextureAtlasSprite sprite,
			double width,
			double height,
			int color
	) {
		Size size = new Size(width, height);
		this.renderPipeline = Objects.requireNonNull(renderPipeline, "renderPipeline");
		this.spriteId = null;
		this.sprite = Objects.requireNonNull(sprite, "sprite");
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.color = color;
		this.alpha = null;
		this.sourceRegion = null;
		this.sourceMode = SourceMode.ATLAS_SPRITE;
	}

	private SpriteRectangle(
			RenderPipeline renderPipeline,
			Identifier spriteId,
			double width,
			double height,
			int color,
			@Nullable Float alpha,
			@Nullable SourceRegion sourceRegion
	) {
		Size size = new Size(width, height);
		this.renderPipeline = Objects.requireNonNull(renderPipeline, "renderPipeline");
		this.spriteId = Objects.requireNonNull(spriteId, "spriteId");
		this.sprite = null;
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.color = color;
		this.alpha = alpha;
		this.sourceRegion = sourceRegion;
		this.sourceMode = sourceRegion != null
				? SourceMode.SOURCE_REGION
				: alpha != null ? SourceMode.ALPHA : SourceMode.COLOR;
	}

	public RenderPipeline getRenderPipeline() {
		return renderPipeline;
	}

	public SpriteRectangle setRenderPipeline(RenderPipeline renderPipeline) {
		this.renderPipeline = Objects.requireNonNull(renderPipeline, "renderPipeline");
		return this;
	}

	public @Nullable Identifier getSpriteId() {
		return spriteId;
	}

	public SpriteRectangle setSpriteId(Identifier spriteId) {
		requireSourceMode(SourceMode.ALPHA, SourceMode.SOURCE_REGION, SourceMode.COLOR);
		this.spriteId = Objects.requireNonNull(spriteId, "spriteId");
		return this;
	}

	public @Nullable TextureAtlasSprite getSprite() {
		return sprite;
	}

	public SpriteRectangle setSprite(TextureAtlasSprite sprite) {
		requireSourceMode(SourceMode.ATLAS_SPRITE);
		this.sprite = Objects.requireNonNull(sprite, "sprite");
		return this;
	}

	public double getWidth() {
		return width;
	}

	public SpriteRectangle setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public SpriteRectangle setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	public int getColor() {
		return color;
	}

	public SpriteRectangle setColor(int color) {
		requireSourceMode(SourceMode.ATLAS_SPRITE, SourceMode.SOURCE_REGION, SourceMode.COLOR);
		this.color = color;
		return this;
	}

	public @Nullable Float getAlpha() {
		return alpha;
	}

	public SpriteRectangle setAlpha(float alpha) {
		requireSourceMode(SourceMode.ALPHA);
		this.alpha = requireAlpha(alpha);
		return this;
	}

	public @Nullable SourceRegion getSourceRegion() {
		return sourceRegion;
	}

	public SpriteRectangle setSourceRegion(SourceRegion sourceRegion) {
		requireSourceMode(SourceMode.SOURCE_REGION);
		this.sourceRegion = Objects.requireNonNull(sourceRegion, "sourceRegion");
		return this;
	}

	@Override
	protected SpriteRectangle self() {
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

	/**
	 * Pixel crop from a GUI sprite. Sprite dimensions describe the full source sprite; source
	 * coordinates and dimensions are independent of the destination layout bounds.
	 */
	public record SourceRegion(
			int spriteWidth,
			int spriteHeight,
			int sourceX,
			int sourceY,
			int sourceWidth,
			int sourceHeight
	) {
		public SourceRegion {
			if (spriteWidth <= 0 || spriteHeight <= 0
					|| sourceX < 0 || sourceY < 0
					|| sourceWidth <= 0 || sourceHeight <= 0
					|| sourceWidth > spriteWidth || sourceHeight > spriteHeight
					|| sourceX > spriteWidth - sourceWidth
					|| sourceY > spriteHeight - sourceHeight) {
				throw new IllegalArgumentException("source region must be positive and contained within the sprite");
			}
		}
	}

	private static float requireAlpha(float alpha) {
		if (!Float.isFinite(alpha) || alpha < 0.0F || alpha > 1.0F) {
			throw new IllegalArgumentException("alpha must be between 0.0 and 1.0");
		}
		return alpha;
	}

	private void requireSourceMode(SourceMode... supportedModes) {
		for (SourceMode supportedMode : supportedModes) {
			if (sourceMode == supportedMode) {
				return;
			}
		}
		throw new IllegalStateException("This property is not available for the sprite's rendering mode");
	}

	private enum SourceMode {
		ATLAS_SPRITE,
		ALPHA,
		SOURCE_REGION,
		COLOR
	}
}
