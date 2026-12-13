package me.hua.gridium.controls;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import me.hua.gridium.core.FrameworkElement;
import me.hua.gridium.core.Size;
import me.hua.gridium.rendering.GridRenderer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * Draws a texture rectangle. Its constructor selects the texture source and sampling mode; setters
 * update properties of that mode without switching backends.
 */
public class TextureRectangle extends FrameworkElement<TextureRectangle> {
	private @Nullable Identifier texture;
	private @Nullable GpuTextureView textureView;
	private @Nullable GpuSampler sampler;
	private double width;
	private double height;
	private @Nullable UvRegion uvRegion;
	private @Nullable RenderPipeline renderPipeline;
	private @Nullable PixelRegion pixelRegion;
	private int color;
	private final RenderingMode renderingMode;

	public TextureRectangle(Identifier texture, double width, double height) {
		this(texture, width, height, new UvRegion(0.0F, 1.0F, 0.0F, 1.0F));
	}

	public TextureRectangle(
			Identifier texture,
			double width,
			double height,
			float u0,
			float u1,
			float v0,
			float v1
	) {
		this(texture, width, height, new UvRegion(u0, u1, v0, v1));
	}

	private TextureRectangle(Identifier texture, double width, double height, UvRegion uvRegion) {
		Size size = new Size(width, height);
		this.texture = Objects.requireNonNull(texture, "texture");
		this.textureView = null;
		this.sampler = null;
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.uvRegion = Objects.requireNonNull(uvRegion, "uvRegion");
		this.renderPipeline = null;
		this.pixelRegion = null;
		this.color = -1;
		this.renderingMode = RenderingMode.IDENTIFIER_UV;
	}

	public TextureRectangle(
			RenderPipeline renderPipeline,
			Identifier texture,
			double width,
			double height,
			float u,
			float v,
			int sourceWidth,
			int sourceHeight,
			int textureWidth,
			int textureHeight
	) {
		this(
				renderPipeline,
				texture,
				width,
				height,
				u,
				v,
				sourceWidth,
				sourceHeight,
				textureWidth,
				textureHeight,
				-1
		);
	}

	public TextureRectangle(
			RenderPipeline renderPipeline,
			Identifier texture,
			double width,
			double height,
			float u,
			float v,
			int sourceWidth,
			int sourceHeight,
			int textureWidth,
			int textureHeight,
			int color
	) {
		Size size = new Size(width, height);
		this.texture = Objects.requireNonNull(texture, "texture");
		this.textureView = null;
		this.sampler = null;
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.uvRegion = null;
		this.renderPipeline = Objects.requireNonNull(renderPipeline, "renderPipeline");
		this.pixelRegion = new PixelRegion(u, v, sourceWidth, sourceHeight, textureWidth, textureHeight);
		this.color = color;
		this.renderingMode = RenderingMode.IDENTIFIER_PIXEL;
	}

	public TextureRectangle(
			GpuTextureView textureView,
			GpuSampler sampler,
			double width,
			double height
	) {
		this(textureView, sampler, width, height, 0.0F, 1.0F, 0.0F, 1.0F);
	}

	public TextureRectangle(
			GpuTextureView textureView,
			GpuSampler sampler,
			double width,
			double height,
			float u0,
			float u1,
			float v0,
			float v1
	) {
		Size size = new Size(width, height);
		this.texture = null;
		this.textureView = Objects.requireNonNull(textureView, "textureView");
		this.sampler = Objects.requireNonNull(sampler, "sampler");
		this.width = size.getWidth();
		this.height = size.getHeight();
		this.uvRegion = new UvRegion(u0, u1, v0, v1);
		this.renderPipeline = null;
		this.pixelRegion = null;
		this.color = -1;
		this.renderingMode = RenderingMode.GPU_UV;
	}

	public @Nullable Identifier getTexture() {
		return texture;
	}

	public TextureRectangle setTexture(Identifier texture) {
		requireRenderingMode(RenderingMode.IDENTIFIER_UV, RenderingMode.IDENTIFIER_PIXEL);
		this.texture = Objects.requireNonNull(texture, "texture");
		return this;
	}

	public @Nullable GpuTextureView getTextureView() {
		return textureView;
	}

	public TextureRectangle setTextureView(GpuTextureView textureView) {
		requireRenderingMode(RenderingMode.GPU_UV);
		this.textureView = Objects.requireNonNull(textureView, "textureView");
		return this;
	}

	public @Nullable GpuSampler getSampler() {
		return sampler;
	}

	public TextureRectangle setSampler(GpuSampler sampler) {
		requireRenderingMode(RenderingMode.GPU_UV);
		this.sampler = Objects.requireNonNull(sampler, "sampler");
		return this;
	}

	public double getWidth() {
		return width;
	}

	public TextureRectangle setWidth(double width) {
		this.width = new Size(width, height).getWidth();
		return this;
	}

	public double getHeight() {
		return height;
	}

	public TextureRectangle setHeight(double height) {
		this.height = new Size(width, height).getHeight();
		return this;
	}

	public @Nullable UvRegion getUvRegion() {
		return uvRegion;
	}

	public TextureRectangle setUvRegion(UvRegion uvRegion) {
		requireRenderingMode(RenderingMode.IDENTIFIER_UV, RenderingMode.GPU_UV);
		this.uvRegion = Objects.requireNonNull(uvRegion, "uvRegion");
		return this;
	}

	public @Nullable RenderPipeline getRenderPipeline() {
		return renderPipeline;
	}

	public TextureRectangle setRenderPipeline(RenderPipeline renderPipeline) {
		requireRenderingMode(RenderingMode.IDENTIFIER_PIXEL);
		this.renderPipeline = Objects.requireNonNull(renderPipeline, "renderPipeline");
		return this;
	}

	public @Nullable PixelRegion getPixelRegion() {
		return pixelRegion;
	}

	public TextureRectangle setPixelRegion(PixelRegion pixelRegion) {
		requireRenderingMode(RenderingMode.IDENTIFIER_PIXEL);
		this.pixelRegion = Objects.requireNonNull(pixelRegion, "pixelRegion");
		return this;
	}

	public int getColor() {
		return color;
	}

	public TextureRectangle setColor(int color) {
		requireRenderingMode(RenderingMode.IDENTIFIER_PIXEL);
		this.color = color;
		return this;
	}

	@Override
	protected TextureRectangle self() {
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

	/** Normalized source-texture coordinates, independent of the destination layout bounds. */
	public record UvRegion(float u0, float u1, float v0, float v1) {
		public UvRegion {
			requireFinite(u0, "u0");
			requireFinite(u1, "u1");
			requireFinite(v0, "v0");
			requireFinite(v1, "v1");
		}
	}

	/**
	 * Source-texture crop in pixels: {@code u}/{@code v} locate its top-left, source dimensions
	 * describe the crop, and texture dimensions describe the full source image.
	 */
	public record PixelRegion(
			float u,
			float v,
			int sourceWidth,
			int sourceHeight,
			int textureWidth,
			int textureHeight
	) {
		public PixelRegion {
			requireFinite(u, "u");
			requireFinite(v, "v");
			if (textureWidth <= 0 || textureHeight <= 0) {
				throw new IllegalArgumentException("texture dimensions must be positive");
			}
		}
	}

	private static void requireFinite(float value, String name) {
		if (!Float.isFinite(value)) {
			throw new IllegalArgumentException(name + " must be finite");
		}
	}

	private void requireRenderingMode(RenderingMode... supportedModes) {
		for (RenderingMode supportedMode : supportedModes) {
			if (renderingMode == supportedMode) {
				return;
			}
		}
		throw new IllegalStateException("This property is not available for the texture's rendering mode");
	}

	private enum RenderingMode {
		IDENTIFIER_UV,
		IDENTIFIER_PIXEL,
		GPU_UV
	}
}
