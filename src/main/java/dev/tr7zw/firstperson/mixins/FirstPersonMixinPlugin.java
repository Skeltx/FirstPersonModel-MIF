package dev.tr7zw.firstperson.mixins;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Keeps optional mod integrations (currently ParCool) out of the mixin config
 * when the target mod is not installed.
 */
public class FirstPersonMixinPlugin implements IMixinConfigPlugin {

    private static final String PARCOOL_MIXIN_PACKAGE = "dev.tr7zw.firstperson.mixins.parcool.";
    private static final String PARCOOL_ANIMATOR = "com.alrex.parcool.client.animation.system.PlayerAnimator";
    private static final String NEA_MIXIN_PACKAGE = "dev.tr7zw.firstperson.mixins.nea.";
    private static final String NEA_TRANSFORMER = "dev.tr7zw.notenoughanimations.logic.PlayerTransformer";

    private static final boolean PARCOOL_LOADED = isClassPresent(PARCOOL_ANIMATOR);
    private static final boolean NEA_LOADED = isClassPresent(NEA_TRANSFORMER);

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith(PARCOOL_MIXIN_PACKAGE)) {
            return PARCOOL_LOADED;
        }
        if (mixinClassName.startsWith(NEA_MIXIN_PACKAGE)) {
            return NEA_LOADED;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    private static boolean isClassPresent(String className) {
        String resource = className.replace('.', '/') + ".class";
        try {
            ClassLoader context = Thread.currentThread().getContextClassLoader();
            if (context != null && context.getResource(resource) != null) {
                return true;
            }
            ClassLoader own = FirstPersonMixinPlugin.class.getClassLoader();
            if (own != null && own.getResource(resource) != null) {
                return true;
            }
            Class.forName(className, false, own != null ? own : context);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

}
