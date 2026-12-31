package slimeknights.mantle.command.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
//? if >=1.17
import com.mojang.blaze3d.pipeline.TextureTarget;
//? if <1.21.5
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
//? if >=1.20 {
import com.mojang.blaze3d.vertex.VertexSorting;
//?}
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.apache.commons.lang3.text.WordUtils;
import org.joml.Matrix4f;
//? if >=1.19.3
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.client.book.BookLoader;
import slimeknights.mantle.client.book.data.BookData;
import slimeknights.mantle.client.screen.book.BookScreen;
import slimeknights.mantle.command.GeneratePackHelper;

import javax.annotation.Nullable;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/** A command for different book operations, currently open and export_images */
public class BookCommand {
  private static final String BOOK_NOT_FOUND = "command.mantle.book_test.not_found";

  private static final String EXPORT_SUCCESS = "command.mantle.book.export.success";
  private static final String EXPORT_SUCCESS_HTML = "command.mantle.book.export.html.success";
  private static final String EXPORT_FAIL = "command.mantle.book.export.error_generic";
  private static final String EXPORT_FAIL_IO = "command.mantle.book.export.error_io";

  private static final String DEFAULT_BOOK_VERSION = "20";
  private static final String VERSION_FULL = "1.20";
  private static final int DEFAULT_SCALE = 2;

  /**
   * Registers this sub command with the root command
   * @param subCommand  Command builder
   */
  public static void register(LiteralArgumentBuilder<FabricClientCommandSource> subCommand) {
    subCommand
      .then(ClientCommandManager.literal("open")
        .then(ClientCommandManager.argument("id", ResourceLocationArgument.id()).suggests(MantleClientCommand.REGISTERED_BOOKS)
          .executes(BookCommand::openBook)))

      .then(ClientCommandManager.literal("export_images")
        // mantle book export_images <domain> [version]
        .then(ClientCommandManager.argument("domain", StringArgumentType.word()).suggests(MantleClientCommand.REGISTERED_BOOK_DOMAINS)
          .then(ClientCommandManager.argument("scale", IntegerArgumentType.integer(1, 16))
            .executes(context -> exportDomainImages(context, IntegerArgumentType.getInteger(context, "scale"))))
          .executes(context -> exportDomainImages(context, DEFAULT_SCALE)))
        // mantle book export_images <domain> [version]
        .then(ClientCommandManager.argument("id", ResourceLocationArgument.id()).suggests(MantleClientCommand.REGISTERED_BOOKS)
          .then(ClientCommandManager.argument("scale", IntegerArgumentType.integer(1, 16))
            .executes(context -> exportImages(context, IntegerArgumentType.getInteger(context, "scale"))))
          .executes(context -> exportImages(context, DEFAULT_SCALE))))

      .then(ClientCommandManager.literal("export_html")
        // mantle book export_html <domain> [version]
        .then(ClientCommandManager.argument("domain", StringArgumentType.word()).suggests(MantleClientCommand.REGISTERED_BOOK_DOMAINS)
          .then(ClientCommandManager.argument("version", StringArgumentType.word())
            .executes(context -> exportDomainHtml(context, StringArgumentType.getString(context, "version"))))
          .executes(context -> exportDomainHtml(context, DEFAULT_BOOK_VERSION)))
        // mantle book export_html <id> [version]
        .then(ClientCommandManager.argument("id", ResourceLocationArgument.id()).suggests(MantleClientCommand.REGISTERED_BOOKS)
          .then(ClientCommandManager.argument("book_key", StringArgumentType.word())
            .executes(context -> exportHTML(context, StringArgumentType.getString(context, "book_key"))))
          .executes(context -> exportHTML(context, ""))));
  }

  /**
   * Opens the specified book
   * @param context  Command context
   * @return  Integer return
   */
  private static int openBook(CommandContext<FabricClientCommandSource> context) {
    ResourceLocation book = context.getArgument("id", ResourceLocation.class);

    BookData bookData = BookLoader.getBook(book);
    if(bookData != null) {
      // Delay execution to ensure chat window is closed
      Minecraft.getInstance().tell(() ->
        bookData.openGui(Component.literal("Book"), "", null, null)
      );
    } else {
      bookNotFound(book);
      return 1;
    }

    return 0;
  }

  /**
   * Renders all images in the book to files
   * @param context  Command context
   * @return  Integer return
   */
  private static int exportImages(CommandContext<FabricClientCommandSource> context, int scale) {
    ResourceLocation book = context.getArgument("id", ResourceLocation.class);
    return doExport(book, scale, false, DEFAULT_BOOK_VERSION);
  }

  /**
   * Renders all images in the books in the given domain to files
   * @param context  Command context
   * @return  Integer return
   */
  private static int exportDomainImages(CommandContext<FabricClientCommandSource> context, int scale) {
    String domain = StringArgumentType.getString(context, "domain");
    for (ResourceLocation book : BookLoader.getAllBooks()) {
      if (domain.equals(book.getNamespace())) {
        int code = doExport(book, scale, false, DEFAULT_BOOK_VERSION);
        if (code != 0) return code;
      }
    }
    return 0;
  }

  /**
   * Exports all pages in the book to HTML and png
   * @param context Command context
   * @return Integer return
   */
  private static int exportHTML(CommandContext<FabricClientCommandSource> context, String bookKey) {
    ResourceLocation book = context.getArgument("id", ResourceLocation.class);
    // if not specified, use book ID as the book key
    if (bookKey.isEmpty()) {
      bookKey = book.getPath() + '_' + DEFAULT_BOOK_VERSION;
    }
    return doExport(book, 2, true, bookKey);
  }

  /**
   * Exports all pages in all books to HTML and png
   * @param context Command context
   * @return Integer return
   */
  private static int exportDomainHtml(CommandContext<FabricClientCommandSource> context, String version) {
    String domain = StringArgumentType.getString(context, "domain");
    for (ResourceLocation book : BookLoader.getAllBooks()) {
      if (domain.equals(book.getNamespace())) {
        int code = doExport(book, 2, true, book.getPath() + '_' + version);
        if (code != 0) return code;
      }
    }
    return 0;
  }

  /**
   * Renders all images in the book to files
   * @param book  Book to export
   * @param scale  Scale to export at
   * @param html  Include HTML
   * @param bookKey  Key of the book to use when exporting it in the header.
   * @return  Integer return
   */
  private static int doExport(ResourceLocation book, int scale, boolean html, String bookKey) {
    BookData bookData = BookLoader.getBook(book);

    Path gameDirectory = Minecraft.getInstance().gameDirectory.toPath();
    // images go in screenshots
    Path screenshotDir = Paths.get(gameDirectory.toString(), /*? if <1.19.3 {*//*"screenshots"*//*?} else {*/Screenshot.SCREENSHOT_DIR/*?}*/, "mantle_book", book.getNamespace(), book.getPath());
    // html goes in root folder
    Path htmlDir = html ? Paths.get(gameDirectory.toString(), "mantle_book", book.getNamespace(), book.getPath().replace('_', '-')) : null;
    if (bookData != null) {
      // ensure outputs exist
      if (!screenshotDir.toFile().mkdirs() && !screenshotDir.toFile().exists()) {
        throw new RuntimeException(Component.translatableEscape(EXPORT_FAIL_IO, screenshotDir).getString());
      }
      if (htmlDir != null && !htmlDir.toFile().mkdirs() && !htmlDir.toFile().exists()) {
        throw new RuntimeException(Component.translatableEscape(EXPORT_FAIL_IO, htmlDir).getString());
      }

      int width = BookScreen.PAGE_WIDTH_UNSCALED * 2 * scale;
      int height = BookScreen.PAGE_HEIGHT_UNSCALED * scale;
      float zFar = 1000.0F + 10000.0F * 3;

      bookData.load();
      BookScreen screen = new BookScreen(Component.literal("Book"), bookData, "", null, null);
      screen.init(/*? if <1.21.11 {*/Minecraft.getInstance(), /*?}*/width / scale, height / scale);
      screen.drawArrows = false;
      screen.mouseInput = false;
      screen.drawText = !html;
      screen.enableAnimations = false;

      //? if >=1.21.6 {
      /*// the renderer of the screens takes the size from the window
      com.mojang.blaze3d.platform.Window window = Minecraft.getInstance().getWindow();
      int windowWidth = window.getWidth();
      int windowHeight = window.getHeight();
      int windowScale = window.getGuiScale();
      net.minecraft.client.gui.render.state.GuiRenderState renderState = new net.minecraft.client.gui.render.state.GuiRenderState();
      //? if >=26.2 {
      /^net.minecraft.client.gui.render.GuiRenderer renderer = new net.minecraft.client.gui.render.GuiRenderer(renderState, Minecraft.getInstance().gameRenderer.featureRenderDispatcher(), java.util.List.of(
        new net.minecraft.client.gui.render.pip.GuiEntityRenderer(Minecraft.getInstance().getEntityRenderDispatcher())));
      ^///?} else {
      net.minecraft.client.gui.render.GuiRenderer renderer = new net.minecraft.client.gui.render.GuiRenderer(renderState, Minecraft.getInstance().renderBuffers().bufferSource(), /^? if >=1.21.9 {^//^Minecraft.getInstance().gameRenderer.getSubmitNodeStorage(), Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher(), ^//^?}^/java.util.List.of(
        new net.minecraft.client.gui.render.pip.GuiEntityRenderer(Minecraft.getInstance().renderBuffers().bufferSource(), Minecraft.getInstance().getEntityRenderDispatcher())));
      //?}
      *///?} else {
      //? if <1.17 {
      /*RenderSystem.matrixMode(GL11.GL_PROJECTION);
      RenderSystem.loadIdentity();
      RenderSystem.ortho(0.0D, width, height, 0.0D, 1000.0D, zFar);
      RenderSystem.matrixMode(GL11.GL_MODELVIEW);
      RenderSystem.pushMatrix();
      RenderSystem.loadIdentity();
      RenderSystem.translatef(0, 0, 1000F - zFar);
      RenderSystem.scalef(scale, scale, 1);
      *///?} else {
      Matrix4f matrix = /*? if <1.19.3 {*//*Matrix4f.orthographic(0.0F, width, 0.0F, height, 1000.0F, zFar)*//*?} else {*/(new Matrix4f()).setOrtho(0.0F, width, height, 0.0F, 1000.0F, zFar)/*?}*/;
      //? if <1.20 {
      /*RenderSystem.setProjectionMatrix(matrix);
      *///?} elif >=1.21.2 {
      /*RenderSystem.setProjectionMatrix(matrix, com.mojang.blaze3d.ProjectionType.ORTHOGRAPHIC);
      *///?} else {
      RenderSystem.setProjectionMatrix(matrix, VertexSorting.ORTHOGRAPHIC_Z);
      //?}

      //? if >=1.20.5 {
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.identity();
      stack.translate(0, 0, 1000F - zFar);
      stack.scale(scale, scale, 1);
      //?} else {
      /*com.mojang.blaze3d.vertex.PoseStack stack = RenderSystem.getModelViewStack();
      stack.pushPose();
      stack.setIdentity();
      stack.translate(0, 0, 1000F - zFar);
      stack.scale(scale, scale, 1);
      *///?}
      RenderSystem.applyModelViewMatrix();
      //?}
      Lighting.setupFor3DItems();
      //?}

      RenderTarget target = new /*? if <1.17 {*//*RenderTarget*//*?} else {*/TextureTarget/*?}*/(/*? if >=1.21.5 {*//*"mantle_book_export", *//*?}*/width, height, /*? if >=26.3 {*//*com.mojang.blaze3d.GpuFormat.RGBA8_UNORM, com.mojang.blaze3d.GpuFormat.D32_FLOAT*//*?} else {*/true/*?}*//*? if >=26.2 <26.3 {*//*, com.mojang.blaze3d.GpuFormat.RGBA8_UNORM*//*?} elif <1.21.2 {*/, Minecraft.ON_OSX/*?}*/);
      //? if >=1.21.5
      /*RenderTarget previousTarget = Minecraft.getInstance().getMainRenderTarget();*/

      try {
        //? if <1.21.6
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        //? if >=1.21.5 {
        /*Minecraft.getInstance()/^? if >=26.2 {^//^.gameRenderer^//^?}^/.mainRenderTarget = target;
        /^? if >=1.21.6 {^/
        /^window.setWidth(width);
        window.setHeight(height);
        window.setGuiScale(scale);
        ^//^?}^/
        *///?} else {
        target.bindWrite(true);
        //?}

        //? if <1.20 {
        /*GuiGraphics gui = new GuiGraphics(new com.mojang.blaze3d.vertex.PoseStack());
        *///?} else {
        GuiGraphics gui = new GuiGraphics(Minecraft.getInstance(), /*? if >=1.21.11 {*//*renderState, 0, 0*//*?} elif >=1.21.6 {*//*renderState*//*?} else {*/buffer/*?}*/);
        //?}

        // title goes export title -> regular title -> path
        String exportTitle = bookData.appearance.exportTitle;
        if (exportTitle.isEmpty()) {
          exportTitle = bookData.appearance.title;
          if (exportTitle.isEmpty()) {
            exportTitle = WordUtils.capitalize(book.getPath().replace('_', ' '));
          }
        }

        // fetch mod display name if possible
        String modName = FabricLoader.getInstance().getModContainer(book.getNamespace())
          .map(mod -> mod.getMetadata().getName())
          .orElse(book.getNamespace());

        do {
          //? if >=1.21.5 {
          /*RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), /^? if >=26.2 {^//^net.minecraft.client.gui.render.GuiRenderer.CLEAR_COLOR^//^?} else {^/0/^?}^/, target.getDepthTexture(), /^? if >=26.2 {^//^0.0^//^?} else {^/1.0/^?}^/);
          *///?} else {
          RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
          //?}

          screen.tick();

          //? if <1.21.5 {
          RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
          //?}

          int page = screen.getPage_();
          // draw text on the cover; we just want it as an image
          if (html) {
            screen.drawText = page < 0;
          }

          gui.pose().pushPose();
          // draw just the pages, the screen background blurs the main render target instead of the export target
          screen.renderPages(gui, 0, 0, 0);
          //? if >=1.21.6 {
          /*renderer.render(/^? if <26.2 {^/RenderSystem.getShaderFog()/^?}^/);
          renderer.incrementFrameNumber();
          *///?} else {
          gui.flush();
          //?}
          gui.pose().popPose();

          try (NativeImage image = takeScreenshot(target)) {
            String pageFormat = page < 0 ? "cover" :  (html ? "clean_" : "page_") + page;
            Path path = Paths.get(screenshotDir.toString(), pageFormat + ".png");

            if (page == -1) { // the cover is half the width
              try (NativeImage scaled = new NativeImage(image.format(), width / 2, height, false)) {
                //? if <1.19.3 {
                /*int left = image.getWidth() / 2 - width / 4;
                for (int y = 0; y < height; y++) {
                  for (int x = 0; x < width / 2; x++) {
                    scaled.setPixelRGBA(x, y, image.getPixelRGBA(left + x, y));
                  }
                }
                *///?} else {
                image.copyRect(scaled, image.getWidth() / 2 - width / 4, 0, 0, 0,
                  width / 2, height, false, false);
                //?}
                scaled.writeToFile(path);
              } catch (Exception e) {
                Mantle.logger.error("Failed to save screenshot", e);
                throw new RuntimeException(Component.translatable(EXPORT_FAIL).getString());
              }
            } else {
              image.writeToFile(path);
            }
          } catch (Exception e) {
            Mantle.logger.error("Failed to save screenshot", e);
            throw new RuntimeException(Component.translatable(EXPORT_FAIL).getString());
          }

          if (html) {
            File file = Paths.get(htmlDir.toString(), page < 0 ? "index.html" : "page-" + page + ".html").toFile();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
              writer.write(page < 0 ? screen.coverToHtml(bookKey, exportTitle, VERSION_FULL, modName) : screen.pageToHtml(bookKey, exportTitle, VERSION_FULL, modName));
            } catch (IOException e) {
              Mantle.logger.error("Failed to export HTML", e);
              throw new RuntimeException(Component.translatable(EXPORT_FAIL).getString());
            }
          }
        } while (screen.nextPage());

        // add gallery page
        if (html) {
          File file = Paths.get(htmlDir.toString(), "gallery.html").toFile();
          try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(galleryHtml(bookKey, exportTitle, modName));
          } catch (IOException e) {
            Mantle.logger.error("Failed to export HTML", e);
            throw new RuntimeException(Component.translatable(EXPORT_FAIL).getString());
          }
        }
      } finally {
        //? if >=1.21.6 {
        /*renderer.close();
        window.setWidth(windowWidth);
        window.setHeight(windowHeight);
        window.setGuiScale(windowScale);
        *///?} else {
        //? if >=1.20.5 {
        stack.popMatrix();
        //?} elif <1.17 {
        /*RenderSystem.popMatrix();
        *///?} else {
        /*stack.popPose();
        *///?}
        //? if >=1.17
        RenderSystem.applyModelViewMatrix();
        //?}
        //? if >=1.21.5 {
        /*Minecraft.getInstance()/^? if >=26.2 {^//^.gameRenderer^//^?}^/.mainRenderTarget = previousTarget;
        *///?} else {
        RenderSystem.defaultBlendFunc();
        target.unbindWrite();
        //?}
        target.destroyBuffers();
      }
    } else {
      bookNotFound(book);
      return 1;
    }

    sendFileMessage(screenshotDir, htmlDir);
    return 0;
  }


  /** Creates the gallery HTML page */
  private static String galleryHtml(String bookName, String title, String mod) {
    return "---\n" +
      "layout: book-gallery\n" +
      "title: " + title + " (" + VERSION_FULL + ") - Gallery" + '\n' +
      "breadcrumb: Gallery\n" +
      "description: Gallery of all pages for " + title + " from " + mod + " in Minecraft " + VERSION_FULL + ".\n" +
      "book: " + bookName + '\n' +
      "link_prefix: ../\n" +
      "link_suffix: /gallery\n" +
      "---\n\n";
  }

  /** Send a message to the player linking the directory */
  private static void sendFileMessage(Path screenshotDir, @Nullable Path htmlDir) {
    Player player = Minecraft.getInstance().player;
    if (player != null) {
      Component fileComponent = GeneratePackHelper.getOutputComponent(screenshotDir);
      if (htmlDir != null) {
        player.displayClientMessage(Component.translatable(EXPORT_SUCCESS_HTML, fileComponent, GeneratePackHelper.getOutputComponent(htmlDir)), false);
      } else {
        player.displayClientMessage(Component.translatable(EXPORT_SUCCESS, fileComponent), false);
      }
    }
  }

  /**
   * Duplicate of {@link net.minecraft.client.Screenshot#takeScreenshot}, but with transparency
   */
  private static NativeImage takeScreenshot(RenderTarget pFramebuffer) {
    int i = pFramebuffer.width;
    int j = pFramebuffer.height;
    //? if >=1.21.5 {
    /*com.mojang.blaze3d.textures.GpuTexture colorTexture = pFramebuffer.getColorTexture();
    if (colorTexture == null) {
      throw new IllegalStateException("Tried to capture screenshot of an incomplete framebuffer");
    }
    int pixelSize = colorTexture.getFormat()./^? if >=26.2 {^//^blockSize^//^?} else {^/pixelSize/^?}^/();
    com.mojang.blaze3d.buffers.GpuBuffer gpuBuffer = RenderSystem.getDevice().createBuffer(
      () -> "Book screenshot buffer",
      /^? if >=1.21.6 {^//^com.mojang.blaze3d.buffers.GpuBuffer.USAGE_COPY_DST | com.mojang.blaze3d.buffers.GpuBuffer.USAGE_MAP_READ,^//^?} else {^/com.mojang.blaze3d.buffers.BufferType.PIXEL_PACK,
      com.mojang.blaze3d.buffers.BufferUsage.STATIC_READ,/^?}^/
      i * j * pixelSize
    );
    com.mojang.blaze3d.systems.CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
    encoder.copyTextureToBuffer(colorTexture, gpuBuffer, 0, /^? if <26.4 {^/() -> {}, /^?}^/0);
    NativeImage nativeimage = new NativeImage(i, j, false);
    try (/^? if >=26.2 {^//^com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView readView = gpuBuffer.map(true, false)^//^?} elif >=1.21.6 {^//^com.mojang.blaze3d.buffers.GpuBuffer.MappedView readView = encoder.mapBuffer(gpuBuffer, true, false)^//^?} else {^/com.mojang.blaze3d.buffers.GpuBuffer.ReadView readView = encoder.readBuffer(gpuBuffer)/^?}^/) {
      for (int y = 0; y < j; y++) {
        for (int x = 0; x < i; x++) {
          int abgr = readView.data().getInt((x + y * i) * pixelSize);
          nativeimage.setPixelABGR(x, j - y - 1, abgr);
        }
      }
    } finally {
      gpuBuffer.close();
    }
    return nativeimage;
    *///?} else {
    NativeImage nativeimage = new NativeImage(i, j, false);
    RenderSystem.bindTexture(pFramebuffer.getColorTextureId());
    nativeimage.downloadTexture(0, false);
    nativeimage.flipY();
    return nativeimage;
    //?}
  }

  public static void bookNotFound(ResourceLocation book) {
    Player player = Minecraft.getInstance().player;
    if (player != null) {
      player.displayClientMessage(Component.translatableEscape(BOOK_NOT_FOUND, book).withStyle(ChatFormatting.RED), false);
    }
  }
}
