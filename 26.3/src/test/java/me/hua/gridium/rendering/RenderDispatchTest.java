package me.hua.gridium.rendering;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.hua.gridium.controls.EntityPreview;
import me.hua.gridium.controls.HorizontalLine;
import me.hua.gridium.controls.GradientRectangle;
import me.hua.gridium.controls.ItemDecorations;
import me.hua.gridium.controls.ItemIcon;
import me.hua.gridium.controls.MapImage;
import me.hua.gridium.controls.BookPreview;
import me.hua.gridium.controls.BannerPatternPreview;
import me.hua.gridium.controls.SkinPreview;
import me.hua.gridium.controls.ProfilerChart;
import me.hua.gridium.controls.Rectangle;
import me.hua.gridium.controls.RectangleOutline;
import me.hua.gridium.controls.SpriteRectangle;
import me.hua.gridium.controls.Text;
import me.hua.gridium.controls.TextHighlight;
import me.hua.gridium.controls.TextureRectangle;
import me.hua.gridium.controls.VerticalLine;
import me.hua.gridium.core.HorizontalAlignment;
import me.hua.gridium.core.Rect;
import me.hua.gridium.core.RenderTransform;
import me.hua.gridium.core.Size;
import me.hua.gridium.core.Thickness;
import me.hua.gridium.core.VerticalAlignment;
import me.hua.gridium.layout.Grid;
import me.hua.gridium.testutil.RecordingGridRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.ResultField;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RenderDispatchTest {
	@Test
	void textContentCanBeUpdatedWithoutChangingItsConstructionMode() {
		Text text = new Text(testFont(), "Loading", 0xFFFFFFFF);

		text.setString("Almost done")
				.setColor(0xFF00FF00)
				.setDrawShadow(false);

		assertEquals("Almost done", text.getString());
		assertEquals(0xFF00FF00, text.getColor());
		assertFalse(text.isDrawShadow());
		assertThrows(
				IllegalStateException.class,
				() -> text.setComponent(Component.literal("Different content mode"))
		);
	}

	@Test
	void spriteAndTextureSourceRegionsRejectInvalidBoundsAndCoordinates() {
		IllegalArgumentException sourceException = assertThrows(
				IllegalArgumentException.class,
				() -> new SpriteRectangle.SourceRegion(16, 16, 14, 0, 4, 4)
		);
		assertTrue(sourceException.getMessage().contains("contained within the sprite"));

		assertThrows(
				IllegalArgumentException.class,
				() -> new TextureRectangle.UvRegion(0.0F, Float.POSITIVE_INFINITY, 0.0F, 1.0F)
		);
		assertThrows(
				IllegalArgumentException.class,
				() -> new TextureRectangle.PixelRegion(0.0F, 0.0F, 4, 4, 0, 16)
		);
	}

	@Test
	void layoutChangesTextureDestinationWithoutChangingUvRegion() {
		TextureRectangle texture = new TextureRectangle(
				Identifier.fromNamespaceAndPath("gridium", "test"),
				20.0,
				10.0,
				0.125F,
				0.875F,
				0.25F,
				0.75F
		).setHorizontalAlignment(HorizontalAlignment.CENTER)
				.setVerticalAlignment(VerticalAlignment.BOTTOM);
		Grid grid = new Grid();
		grid.add(texture);
		grid.measure(new Size(100.0, 60.0));
		grid.arrange(new Rect(10.0, 20.0, 100.0, 60.0));

		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();
		texture.render(recordingRenderer.renderer());

		assertBounds(texture.getBounds(), new Rect(50.0, 70.0, 20.0, 10.0));
		assertEquals(new TextureRectangle.UvRegion(0.125F, 0.875F, 0.25F, 0.75F), texture.getUvRegion());
		RecordingGridRenderer.Call renderCall = recordingRenderer.calls().getFirst();
		assertEquals("render", renderCall.methodName());
		assertSame(texture, renderCall.arguments()[0]);
	}

	@Test
	void textureRectangleRendererDispatchesDestinationBoundsAndUvCoordinates() {
		Identifier textureId = Identifier.fromNamespaceAndPath("gridium", "uv-test");
		TextureRectangle texture = new TextureRectangle(
				textureId,
				14.0,
				9.0,
				0.125F,
				0.875F,
				0.25F,
				0.75F
		);
		texture.arrange(new Rect(10.6, 20.4, 14.4, 8.6));
		RecordingTextureBlitter recordingBlitter = new RecordingTextureBlitter();

		new TextureRectangleRenderer(recordingBlitter.blitter()).render(texture);

		assertBlitCall(
				recordingBlitter.calls().getFirst(),
				textureId,
				11,
				20,
				25,
				29,
				0.125F,
				0.875F,
				0.25F,
				0.75F
		);
	}

	@Test
	void textureRectangleRendererDispatchesPixelSourceRegionColorAndPipeline() {
		RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
		Identifier textureId = Identifier.fromNamespaceAndPath("gridium", "pixel-test");
		TextureRectangle texture = new TextureRectangle(
				pipeline,
				textureId,
				31.0,
				19.0,
				7.5F,
				11.25F,
				13,
				17,
				128,
				96,
				0x7F12AB34
		);
		texture.arrange(new Rect(4.6, 7.4, 31.6, 18.6));
		RecordingTextureBlitter recordingBlitter = new RecordingTextureBlitter();

		new TextureRectangleRenderer(recordingBlitter.blitter()).render(texture);

		assertBlitCall(
				recordingBlitter.calls().getFirst(),
				pipeline,
				textureId,
				5,
				7,
				7.5F,
				11.25F,
				31,
				19,
				13,
				17,
				128,
				96,
				0x7F12AB34
		);
	}

	@Test
	void renderDispatchPreservesRectangleAndTextDrawingProperties() {
		Rectangle rectangle = new Rectangle(12.0, 8.0, 0x7F12AB34);
		rectangle.arrange(new Rect(3.0, 5.0, 12.0, 8.0));
		Text text = new Text(testFont(), "Gridium", 0xFFABCDEF, false);
		text.arrange(new Rect(21.0, 34.0, 40.0, 9.0));

		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();
		rectangle.render(recordingRenderer.renderer());
		text.render(recordingRenderer.renderer());

		assertEquals(2, recordingRenderer.calls().size());
		assertSame(rectangle, recordingRenderer.calls().get(0).arguments()[0]);
		assertEquals(0x7F12AB34, rectangle.getColor());
		assertSame(text, recordingRenderer.calls().get(1).arguments()[0]);
		assertEquals("Gridium", text.getString());
		assertEquals(0xFFABCDEF, text.getColor());
		assertFalse(text.drawsShadow());
		assertBounds(rectangle.getBounds(), new Rect(3.0, 5.0, 12.0, 8.0));
		assertBounds(text.getBounds(), new Rect(21.0, 34.0, 40.0, 9.0));
	}

	@Test
	void layoutAndPixelRoundingPreserveTextAndRectangleDrawingProperties() {
		Rectangle rectangle = new Rectangle(12.0, 8.0, 0x7F123456)
				.setMargin(new Thickness(2.0, 3.0, 4.0, 5.0));
		Text text = new Text(testFont(), "Gridium", 0xFFABCDEF, true)
				.setMargin(new Thickness(1.0, 2.0, 3.0, 4.0));
		Grid grid = new Grid();
		grid.add(rectangle);

		grid.measure(new Size(100.0, 80.0));
		grid.arrange(new Rect(10.6, 20.4, 100.0, 80.0));
		text.arrange(new Rect(15.4, 25.6, 42.0, 10.0));

		PixelBounds rectangleBounds = PixelBounds.from(rectangle.getBounds());
		assertEquals(13, rectangleBounds.left());
		assertEquals(23, rectangleBounds.top());
		assertEquals(25, rectangleBounds.right());
		assertEquals(31, rectangleBounds.bottom());
		assertEquals(12, rectangleBounds.width());
		assertEquals(8, rectangleBounds.height());
		assertEquals(0x7F123456, rectangle.getColor());
		assertEquals(0xFFABCDEF, text.getColor());
		assertTrue(text.drawsShadow());
		assertEquals("Gridium", text.getString());
		assertEquals(1.0, text.getMargin().getLeft());
		assertEquals(2.0, text.getMargin().getTop());
		assertEquals(3.0, text.getMargin().getRight());
		assertEquals(4.0, text.getMargin().getBottom());
	}

	@Test
	void layoutPreservesSpriteSourceRegionColorAndFinalPixelBounds() {
		SpriteRectangle sprite = new SpriteRectangle(
				RenderPipelines.GUI_TEXTURED,
				Identifier.fromNamespaceAndPath("gridium", "layout-preserved"),
				31.0,
				19.0,
				128,
				96,
				7,
				11,
				13,
				17,
				0x7F12AB34
		).setHorizontalAlignment(HorizontalAlignment.RIGHT)
				.setVerticalAlignment(VerticalAlignment.BOTTOM)
				.setMargin(new Thickness(1.0, 2.0, 3.0, 4.0));
		Grid grid = new Grid();
		grid.add(sprite);

		grid.measure(new Size(100.0, 80.0));
		grid.arrange(new Rect(10.6, 20.4, 100.0, 80.0));

		PixelBounds bounds = PixelBounds.from(sprite.getBounds());
		assertEquals(77, bounds.left());
		assertEquals(77, bounds.top());
		assertEquals(108, bounds.right());
		assertEquals(96, bounds.bottom());
		assertEquals(31, bounds.width());
		assertEquals(19, bounds.height());
		assertEquals(0x7F12AB34, sprite.getColor());
		assertEquals(
				new SpriteRectangle.SourceRegion(128, 96, 7, 11, 13, 17),
				sprite.getSourceRegion()
		);
		assertSame(RenderPipelines.GUI_TEXTURED, sprite.getRenderPipeline());
	}

	@Test
	void zeroWidthWrappedTextDispatchesItsContentAndLayoutBounds() {
		FormattedText content = Component.literal("wrapped text");
		Text text = new Text(testFont(), content, 0, 0xFFABCDEF, false);
		text.arrange(new Rect(4.5, 6.5, 0.0, 8.0));
		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();

		text.render(recordingRenderer.renderer());

		RecordingGridRenderer.Call call = recordingRenderer.calls().getFirst();
		assertEquals("renderWrapped", call.methodName());
		assertSame(text, call.arguments()[0]);
		assertSame(content, call.arguments()[1]);
		assertEquals(0, text.getWrapWidth());
		assertEquals(0xFFABCDEF, text.getColor());
		assertFalse(text.drawsShadow());
		assertBounds(text.getBounds(), new Rect(4.5, 6.5, 0.0, 8.0));
	}

	@Test
	void zeroLengthLinesAndEdgeCropSpritesStillDispatchTheirDrawingData() {
		int color = 0x7F12AB34;
		HorizontalLine horizontalLine = new HorizontalLine(0.0, color);
		VerticalLine verticalLine = new VerticalLine(0.0, color);
		SpriteRectangle sprite = new SpriteRectangle(
				RenderPipelines.GUI_TEXTURED,
				Identifier.fromNamespaceAndPath("gridium", "sprite-boundary"),
				4.0,
				4.0,
				16,
				16,
				12,
				12,
				4,
				4,
				color
		);
		horizontalLine.arrange(new Rect(1.5, 2.5, 0.0, 1.0));
		verticalLine.arrange(new Rect(3.5, 4.5, 1.0, 0.0));
		sprite.arrange(new Rect(7.5, 8.5, 4.0, 4.0));
		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();

		horizontalLine.render(recordingRenderer.renderer());
		verticalLine.render(recordingRenderer.renderer());
		sprite.render(recordingRenderer.renderer());

		assertEquals(3, recordingRenderer.calls().size());
		assertSame(horizontalLine, recordingRenderer.calls().get(0).arguments()[0]);
		assertSame(verticalLine, recordingRenderer.calls().get(1).arguments()[0]);
		assertSame(sprite, recordingRenderer.calls().get(2).arguments()[0]);
		assertEquals(color, horizontalLine.getColor());
		assertEquals(color, verticalLine.getColor());
		assertEquals(color, sprite.getColor());
		assertEquals(new SpriteRectangle.SourceRegion(16, 16, 12, 12, 4, 4), sprite.getSourceRegion());
		assertBounds(horizontalLine.getBounds(), new Rect(1.5, 2.5, 0.0, 1.0));
		assertBounds(verticalLine.getBounds(), new Rect(3.5, 4.5, 1.0, 0.0));
		assertBounds(sprite.getBounds(), new Rect(7.5, 8.5, 4.0, 4.0));
	}

	@Test
	void renderTransformIsScopedAroundTheElementRenderCall() {
		TextureRectangle texture = new TextureRectangle(
				Identifier.fromNamespaceAndPath("gridium", "test"),
				10.0,
				6.0
		).setLayoutScale(2.0, 3.0)
				.setRenderTransform(new RenderTransform(4.0, 5.0, 1.5, 2.0, 30.0))
				.setRenderTransformOrigin(0.25, 0.75);
		texture.arrange(new Rect(10.0, 20.0, 20.0, 18.0));
		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();

		texture.render(recordingRenderer.renderer());

		assertEquals(3, recordingRenderer.calls().size());
		assertEquals("pushElementTransform", recordingRenderer.calls().get(0).methodName());
		assertEquals("render", recordingRenderer.calls().get(1).methodName());
		assertEquals("popElementTransform", recordingRenderer.calls().get(2).methodName());
		assertSame(texture, recordingRenderer.calls().get(1).arguments()[0]);
		assertEquals(texture.getRenderTransform(), recordingRenderer.calls().get(0).arguments()[3]);
		assertEquals(0.25, recordingRenderer.calls().get(0).arguments()[4]);
		assertEquals(0.75, recordingRenderer.calls().get(0).arguments()[5]);
	}

	@Test
	void itemDecorationsCanUseMinecraftDefaultCountText() {
		ItemDecorations decorations = new ItemDecorations(testFont(), ItemStack.EMPTY);

		assertNull(decorations.getCountText());
	}

	@Test
	void renderDispatchPreservesGradientAndOutlineDrawingProperties() {
		GradientRectangle gradient = new GradientRectangle(
				24.0,
				16.0,
				0xFF123456,
				0xFFABCDEF
		);
		RectangleOutline outline = new RectangleOutline(18.0, 12.0, 0x7F445566);
		gradient.arrange(new Rect(2.0, 4.0, 24.0, 16.0));
		outline.arrange(new Rect(30.0, 34.0, 18.0, 12.0));
		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();

		gradient.render(recordingRenderer.renderer());
		outline.render(recordingRenderer.renderer());

		assertEquals(2, recordingRenderer.calls().size());
		assertEquals("render", recordingRenderer.calls().get(0).methodName());
		assertSame(gradient, recordingRenderer.calls().get(0).arguments()[0]);
		assertEquals(0xFF123456, gradient.getFirstColor());
		assertEquals(0xFFABCDEF, gradient.getSecondColor());
		assertBounds(gradient.getBounds(), new Rect(2.0, 4.0, 24.0, 16.0));
		assertEquals("render", recordingRenderer.calls().get(1).methodName());
		assertSame(outline, recordingRenderer.calls().get(1).arguments()[0]);
		assertEquals(0x7F445566, outline.getColor());
		assertBounds(outline.getBounds(), new Rect(30.0, 34.0, 18.0, 12.0));
	}

	@Test
	void renderDispatchPreservesBackdropAndHighlightDrawingProperties() {
		Text backdrop = new Text(
				testFont(),
				Component.literal("Gridium"),
				96,
				0xFFABCDEF
		);
		TextHighlight highlight = new TextHighlight(44.0, 12.0, true);
		backdrop.arrange(new Rect(4.6, 7.4, 100.0, 13.0));
		highlight.arrange(new Rect(20.4, 30.6, 44.0, 12.0));
		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();

		backdrop.render(recordingRenderer.renderer());
		highlight.render(recordingRenderer.renderer());

		assertEquals(2, recordingRenderer.calls().size());
		assertEquals("renderWithBackdrop", recordingRenderer.calls().get(0).methodName());
		assertSame(backdrop, recordingRenderer.calls().get(0).arguments()[0]);
		assertEquals("Gridium", backdrop.getComponent().getString());
		assertEquals(96, backdrop.getBackdropWidth());
		assertEquals(0xFFABCDEF, backdrop.getColor());
		assertEquals("render", recordingRenderer.calls().get(1).methodName());
		assertSame(highlight, recordingRenderer.calls().get(1).arguments()[0]);
		assertTrue(highlight.invertsText());
		assertBounds(backdrop.getBounds(), new Rect(4.6, 7.4, 100.0, 13.0));
		assertBounds(highlight.getBounds(), new Rect(20.4, 30.6, 44.0, 12.0));
	}

	@Test
	void renderDispatchPreservesItemIconAndDecorationProperties() {
		ItemIcon icon = new ItemIcon(ItemStack.EMPTY, 1234);
		ItemDecorations decorations = new ItemDecorations(
				testFont(),
				ItemStack.EMPTY,
				"64"
		);
		icon.arrange(new Rect(5.0, 6.0, 16.0, 16.0));
		decorations.arrange(new Rect(25.0, 26.0, 16.0, 16.0));
		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();

		icon.render(recordingRenderer.renderer());
		decorations.render(recordingRenderer.renderer());

		assertEquals(2, recordingRenderer.calls().size());
		assertEquals("render", recordingRenderer.calls().get(0).methodName());
		assertSame(icon, recordingRenderer.calls().get(0).arguments()[0]);
		assertSame(ItemStack.EMPTY, icon.getItemStack());
		assertEquals(1234, icon.getSeed());
		assertNull(icon.getOwner());
		assertBounds(icon.getBounds(), new Rect(5.0, 6.0, 16.0, 16.0));
		assertEquals("render", recordingRenderer.calls().get(1).methodName());
		assertSame(decorations, recordingRenderer.calls().get(1).arguments()[0]);
		assertSame(ItemStack.EMPTY, decorations.getItemStack());
		assertEquals("64", decorations.getCountText());
		assertBounds(decorations.getBounds(), new Rect(25.0, 26.0, 16.0, 16.0));
	}

	@Test
	void renderDispatchPreservesEntityPreviewProperties() {
		EntityRenderState renderState = new EntityRenderState();
		EntityRenderState replacementState = new EntityRenderState();
		EntityPreview preview = new EntityPreview(
				renderState,
				64.0,
				48.0,
				24.0F,
				new Vector3f(3.0F, 4.0F, 5.0F),
				new Quaternionf().rotateY(0.5F),
				new Quaternionf().rotateX(0.25F)
		);
		preview.setRenderState(replacementState);
		preview.arrange(new Rect(40.0, 50.0, 64.0, 48.0));
		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();

		preview.render(recordingRenderer.renderer());

		assertEquals(1, recordingRenderer.calls().size());
		assertEquals("render", recordingRenderer.calls().getFirst().methodName());
		assertSame(preview, recordingRenderer.calls().getFirst().arguments()[0]);
		assertSame(replacementState, preview.getRenderState());
		assertEquals(24.0F, preview.getScale());
		assertEquals(3.0F, preview.getTranslation().x());
		assertEquals(4.0F, preview.getTranslation().y());
		assertEquals(5.0F, preview.getTranslation().z());
		assertEquals(new Quaternionf().rotateY(0.5F), preview.getRotation());
		assertEquals(new Quaternionf().rotateX(0.25F), preview.getOverrideCameraAngle());
		assertBounds(preview.getBounds(), new Rect(40.0, 50.0, 64.0, 48.0));
	}

	@Test
	void renderDispatchPreservesPreviewAndChartPropertiesAndPixelBounds() {
		ModelPart emptyPart = new ModelPart(List.of(), java.util.Map.of());
		Model.Simple skinModel = new Model.Simple(emptyPart, texture -> null);
		BookModel bookModel = new BookModel(BookModel.createBodyLayer().bakeRoot());
		BannerFlagModel bannerModel = new BannerFlagModel(
				BannerFlagModel.createFlagLayer(false).bakeRoot()
		);

		MapRenderState mapState = new MapRenderState();
		mapState.texture = Identifier.fromNamespaceAndPath("gridium", "map");
		MapImage map = new MapImage(mapState);

		SkinPreview skin = new SkinPreview(
				skinModel,
				Identifier.fromNamespaceAndPath("gridium", "skin"),
				72.0,
				48.0,
				24.0F,
				0.25F,
				-0.5F,
				12.0F
		);
		BookPreview book = new BookPreview(
				bookModel,
				Identifier.fromNamespaceAndPath("gridium", "book"),
				64.0,
				40.0,
				32.0F,
				0.75F,
				0.25F
		);
		BannerPatternPreview banner = new BannerPatternPreview(
				bannerModel,
				DyeColor.RED,
				BannerPatternLayers.EMPTY,
				56.0,
				72.0
		);
		ProfilerChart chart = new ProfilerChart(
				List.of(new ResultField("tick", 50.0, 50.0, 10)),
				120.0,
				60.0
		);

		map.arrange(new Rect(1.4, 2.6, 128.0, 128.0));
		skin.arrange(new Rect(4.6, 7.4, 72.0, 48.0));
		book.arrange(new Rect(10.6, 20.4, 64.0, 40.0));
		banner.arrange(new Rect(30.6, 40.4, 56.0, 72.0));
		chart.arrange(new Rect(50.6, 60.4, 120.0, 60.0));

		RecordingGridRenderer recordingRenderer = new RecordingGridRenderer();
		map.render(recordingRenderer.renderer());
		skin.render(recordingRenderer.renderer());
		book.render(recordingRenderer.renderer());
		banner.render(recordingRenderer.renderer());
		chart.render(recordingRenderer.renderer());

		assertEquals(5, recordingRenderer.calls().size());
		assertSame(map, recordingRenderer.calls().get(0).arguments()[0]);
		assertSame(skin, recordingRenderer.calls().get(1).arguments()[0]);
		assertSame(book, recordingRenderer.calls().get(2).arguments()[0]);
		assertSame(banner, recordingRenderer.calls().get(3).arguments()[0]);
		assertSame(chart, recordingRenderer.calls().get(4).arguments()[0]);
		assertEquals(24.0F, skin.getScale());
		assertEquals(0.25F, skin.getRotationX());
		assertEquals(-0.5F, skin.getRotationY());
		assertEquals(12.0F, skin.getPivotY());
		assertEquals(32.0F, book.getScale());
		assertEquals(0.75F, book.getOpen());
		assertEquals(0.25F, book.getFlip());
		assertSame(DyeColor.RED, banner.getBaseColor());
		assertSame(BannerPatternLayers.EMPTY, banner.getPatterns());
		assertEquals(1, chart.getChartData().size());
		assertBounds(map.getBounds(), new Rect(1.4, 2.6, 128.0, 128.0));
		assertBounds(skin.getBounds(), new Rect(4.6, 7.4, 72.0, 48.0));
		assertBounds(book.getBounds(), new Rect(10.6, 20.4, 64.0, 40.0));
		assertBounds(banner.getBounds(), new Rect(30.6, 40.4, 56.0, 72.0));
		assertBounds(chart.getBounds(), new Rect(50.6, 60.4, 120.0, 60.0));
	}

	private static void assertBlitCall(BlitCall call, Object... expectedArguments) {
		assertEquals("blit", call.methodName());
		assertArrayEquals(expectedArguments, call.arguments());
	}

	private static Font testFont() {
		return new Font(new Font.Provider() {
			@Override
			public net.minecraft.client.gui.GlyphSource glyphs(net.minecraft.network.chat.FontDescription description) {
				return null;
			}

			@Override
			public net.minecraft.client.gui.font.glyphs.EffectGlyph effect() {
				return null;
			}
		});
	}

	private static final class RecordingTextureBlitter implements InvocationHandler {
		private final List<BlitCall> calls = new ArrayList<>();
		private final TextureRectangleRenderer.TextureBlitter blitter =
				(TextureRectangleRenderer.TextureBlitter) Proxy.newProxyInstance(
						TextureRectangleRenderer.TextureBlitter.class.getClassLoader(),
						new Class<?>[]{TextureRectangleRenderer.TextureBlitter.class},
						this
				);

		TextureRectangleRenderer.TextureBlitter blitter() {
			return blitter;
		}

		List<BlitCall> calls() {
			return List.copyOf(calls);
		}

		@Override
		public Object invoke(Object proxy, Method method, Object[] arguments) {
			calls.add(new BlitCall(method.getName(), arguments.clone()));
			return null;
		}
	}

	private record BlitCall(String methodName, Object[] arguments) {
	}

	private static void assertBounds(Rect actual, Rect expected) {
		assertEquals(expected.getX(), actual.getX());
		assertEquals(expected.getY(), actual.getY());
		assertEquals(expected.getWidth(), actual.getWidth());
		assertEquals(expected.getHeight(), actual.getHeight());
	}
}
