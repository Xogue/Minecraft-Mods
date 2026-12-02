// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (c) 2026 Xogue

package com.xogue.adaptivesneak.config;

import java.util.List;

import org.jspecify.annotations.NonNull;

import com.mojang.blaze3d.platform.InputConstants;
import com.xogue.adaptivesneak.SneakIndicator;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class SneakIndicatorConfigScreen extends Screen {
    // CONSTANTS
    private static final int PREFERRED_CONTROL_WIDTH = 100;
    private static final int TITLE_TOP_OFFSET = 18;
    private static final int INDICATOR_HELP_TOP_OFFSET = 32;
    private static final int VISIBILITY_TOP_OFFSET = 94;
    private static final int MODE_TOP_OFFSET = 118;
    private static final int THRESHOLD_TOP_OFFSET = 70;
    private static final int DOUBLE_TAP_TOP_OFFSET = 142;
    private static final int COLUMN_GAP = 10;
    private static final int BOTTOM_MARGIN = 8;

    private static final int BACKGROUND_COLOR = 0x88000000;
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int LABEL_COLOR = 0xFFBDBDBD;
    private static final int THRESHOLD_COLOR = 0xFFFFFFFF;
    private static final int SHARE_SETTINGS_COLOR = 0xFFBDBDBD;

    // STATE
    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;
    private EditBox holdThreshold;
    private EditBox doubleTapWindow;
    private Button visibilityButton;
    private Button modeButton;
    private Button doneButton;

    private Component visibilitySettingLabel;
    private Component modeSettingLabel;
    private Component holdThresholdLabel;
    private Component doubleTapWindowLabel;
    private int labelCenterX;
    private String visibilityShown;
    private String visibilityHidden;
    private List<Component> indicatorControls;
    private String modeSingle;
    private String modeDouble;
    private String indicatorHelpText;
    private String shareSettingsLabel;
    private String doneButtonLabel;

    @Override
    protected void init() {
        visibilitySettingLabel = Component.translatable("screen.adaptive_sneak.indicator.label");
        modeSettingLabel = Component.translatable("screen.adaptive_sneak.mode.label");
        holdThresholdLabel = Component.translatable("screen.adaptive_sneak.hold_threshold.label");
        doubleTapWindowLabel = Component.translatable("screen.adaptive_sneak.double_tap.label");
        visibilityShown = Component.translatable("screen.adaptive_sneak.indicator.shown").getString();
        visibilityHidden = Component.translatable("screen.adaptive_sneak.indicator.hidden").getString();
        indicatorControls = List.of(
                controlTooltipLine("screen.adaptive_sneak.indicator.drag_control"),
                controlTooltipLine("screen.adaptive_sneak.indicator.visibility_help"),
                controlTooltipLine("screen.adaptive_sneak.indicator.reset_control"));
        modeSingle = Component.translatable("screen.adaptive_sneak.mode.single").getString();
        modeDouble = Component.translatable("screen.adaptive_sneak.mode.double").getString();
        indicatorHelpText = Component.translatable("screen.adaptive_sneak.indicator.help").getString();
        shareSettingsLabel = Component.translatable("screen.adaptive_sneak.shared_settings").getString();
        doneButtonLabel = Component.translatable("gui.done").getString();

        int labelWidth = Math.max(font.width(holdThresholdLabel),
                Math.max(font.width(visibilitySettingLabel), font.width(modeSettingLabel)));
        labelWidth = Math.max(labelWidth, font.width(doubleTapWindowLabel));
        int controlWidth = Math.min(PREFERRED_CONTROL_WIDTH, width - labelWidth - COLUMN_GAP - 20);
        int columnOne = (width - labelWidth - COLUMN_GAP - controlWidth) / 2;
        int columnTwo = columnOne + labelWidth + COLUMN_GAP;
        labelCenterX = columnOne + labelWidth / 2;

        holdThreshold = new EditBox(font, columnTwo, THRESHOLD_TOP_OFFSET, controlWidth, 20, holdThresholdLabel);
        holdThreshold.setTooltip(Tooltip.create(Component.translatable("screen.adaptive_sneak.hold_threshold")));
        holdThreshold.setMaxLength(5);
        holdThreshold.setValue(Long.toString(AdaptiveSneakConfig.holdThresholdMillis()));
        holdThreshold.setResponder(this::onThresholdChange);
        addRenderableWidget(holdThreshold);

        visibilityButton = addRenderableWidget(Button.builder(visibilityLabel(), this::onVisibilityClick)
                .bounds(columnTwo, VISIBILITY_TOP_OFFSET, controlWidth, 20)
                .build());

        modeButton = addRenderableWidget(Button.builder(modeLabel(), this::onModeClick)
                .bounds(columnTwo, MODE_TOP_OFFSET, controlWidth, 20)
                .build());

        doubleTapWindow = new EditBox(font, columnTwo, DOUBLE_TAP_TOP_OFFSET, controlWidth, 20, doubleTapWindowLabel);
        doubleTapWindow.setTooltip(Tooltip.create(Component.translatable("screen.adaptive_sneak.double_tap.help")));
        doubleTapWindow.setMaxLength(5);
        doubleTapWindow.setValue(Long.toString(AdaptiveSneakConfig.doubleTapWindowMillis()));
        doubleTapWindow.setResponder(this::onDoubleTapWindowChange);
        addRenderableWidget(doubleTapWindow);

        doneButton = addRenderableWidget(Button.builder(Component.literal(doneButtonLabel), button -> onClose())
                .bounds((width - controlWidth) / 2, height - BOTTOM_MARGIN - 20, controlWidth, 20)
                .build());
    }

    private static Component controlTooltipLine(String translationKey) {
        String line = Component.translatable(translationKey).getString();
        int colon = line.indexOf(':');
        if (colon < 0) {
            return Component.literal(line);
        }
        return Component.empty()
                .append(Component.literal(line.substring(0, colon))
                        .withStyle(style -> style.withColor(0xFFAA00)))
                .append(Component.literal(line.substring(colon)));
    }

    private void onModeClick(Button button) {
        boolean doublePressRequired = AdaptiveSneakConfig.doublePressRequired();
        AdaptiveSneakConfig.setDoublePressRequired(!doublePressRequired);
        AdaptiveSneakConfig.save();
        button.setMessage(modeLabel());
    }

    private void onVisibilityClick(Button button) {
        boolean showIndicator = AdaptiveSneakConfig.showIndicator();
        AdaptiveSneakConfig.setShowIndicator(!showIndicator);
        AdaptiveSneakConfig.save();
        button.setMessage(visibilityLabel());
    }

    private void onThresholdChange(String value) {
        try {
            long milliseconds = Long.parseLong(value);
            AdaptiveSneakConfig.setHoldThresholdMillis(milliseconds);
            AdaptiveSneakConfig.save();
            holdThreshold.setTextColor(0xFFE0E0E0);
        } catch (IllegalArgumentException exception) {
            // Keep the last valid setting; an incomplete edit never overwrites it.
            holdThreshold.setTextColor(0xFFFF6060);
        }
    }

    private void onDoubleTapWindowChange(String value) {
        try {
            AdaptiveSneakConfig.setDoubleTapWindowMillis(Long.parseLong(value));
            AdaptiveSneakConfig.save();
            doubleTapWindow.setTextColor(0xFFE0E0E0);
        } catch (IllegalArgumentException exception) {
            doubleTapWindow.setTextColor(0xFFFF6060);
        }
    }

    private Component modeLabel() {
        return Component.literal(AdaptiveSneakConfig.doublePressRequired() ? modeDouble : modeSingle);
    }

    private Component visibilityLabel() {
        return Component.literal(AdaptiveSneakConfig.showIndicator() ? visibilityShown : visibilityHidden);
    }

    public SneakIndicatorConfigScreen() {
        super(Component.translatable("screen.adaptive_sneak.indicator.title"));
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        boolean visible = AdaptiveSneakConfig.showIndicator();
        graphics.fill(0, 0, width, height, BACKGROUND_COLOR);
        graphics.centeredText(font, title, width / 2, TITLE_TOP_OFFSET, TITLE_COLOR);
        graphics.centeredText(font, indicatorHelpText, width / 2, INDICATOR_HELP_TOP_OFFSET, LABEL_COLOR);
        graphics.centeredText(font, visibilitySettingLabel, labelCenterX, VISIBILITY_TOP_OFFSET + 6, LABEL_COLOR);
        graphics.centeredText(font, modeSettingLabel, labelCenterX, MODE_TOP_OFFSET + 6, LABEL_COLOR);

        int x = SneakIndicator.xForWidth(width);
        int y = SneakIndicator.yForHeight(height);
        SneakIndicator.draw(graphics, x, y, visible, dragging || isInside(mouseX, mouseY, x, y));
        graphics.centeredText(font, holdThresholdLabel, labelCenterX, THRESHOLD_TOP_OFFSET + 6, THRESHOLD_COLOR);
        graphics.centeredText(font, doubleTapWindowLabel, labelCenterX, DOUBLE_TAP_TOP_OFFSET + 6, LABEL_COLOR);
        graphics.centeredText(font, shareSettingsLabel, width / 2, doneButton.getY() - 14, SHARE_SETTINGS_COLOR);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (!dragging && isInside(mouseX, mouseY, x, y)) {
            graphics.setComponentTooltipForNextFrame(font, indicatorControls, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        int x = SneakIndicator.xForWidth(width);
        int y = SneakIndicator.yForHeight(height);
        if (event.button() == InputConstants.MOUSE_BUTTON_MIDDLE && isInside(event.x(), event.y(), x, y)) {
            AdaptiveSneakConfig.setShowIndicator(!AdaptiveSneakConfig.showIndicator());
            AdaptiveSneakConfig.save();
            visibilityButton.setMessage(visibilityLabel());
            return true;
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT && isInside(event.x(), event.y(), x, y)) {
            dragging = false;
            setDragging(false);
            AdaptiveSneakConfig.resetIndicatorPosition();
            AdaptiveSneakConfig.save();
            return true;
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && isInside(event.x(), event.y(), x, y)) {
            dragging = true;
            dragOffsetX = event.x() - x;
            dragOffsetY = event.y() - y;
            setDragging(true);
            return true;
        }
        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (dragging) {
            updatePosition(mouseX - dragOffsetX, mouseY - dragOffsetY);
        }
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent event, double deltaX, double deltaY) {
        if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            updatePosition(event.x() - dragOffsetX, event.y() - dragOffsetY);
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent event) {
        if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            updatePosition(event.x() - dragOffsetX, event.y() - dragOffsetY);
            dragging = false;
            setDragging(false);
            AdaptiveSneakConfig.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        dragging = false;
        setDragging(false);
        AdaptiveSneakConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void updatePosition(double x, double y) {
        int availableWidth = Math.max(1, width - SneakIndicator.SIZE);
        int availableHeight = Math.max(1, height - SneakIndicator.SIZE);
        float normalizedX = (float) (Math.max(0.0, Math.min(availableWidth, x)) / availableWidth);
        float normalizedY = (float) (Math.max(0.0, Math.min(availableHeight, y)) / availableHeight);
        AdaptiveSneakConfig.setIndicatorPosition(normalizedX, normalizedY);
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + SneakIndicator.SIZE
                && mouseY >= y && mouseY < y + SneakIndicator.SIZE;
    }
}
