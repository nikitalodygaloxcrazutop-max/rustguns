package com.rustguns.client;

import com.rustguns.entity.BulletEntity;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;

/** Пулю не рисуем: видно только трассер из частиц. */
public class BulletRenderer extends EntityRenderer<BulletEntity, EntityRenderState> {
    public BulletRenderer(EntityRendererFactory.Context ctx) { super(ctx); }

    @Override public EntityRenderState createRenderState() { return new EntityRenderState(); }
}
