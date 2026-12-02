package com.heavenexile.enchantment;

public final class ZhanYaoSwordEnchantmentContext {
	private static final ThreadLocal<Boolean> ALLOW_CONFLICTS = new ThreadLocal<>();

	private ZhanYaoSwordEnchantmentContext() {
	}

	public static void begin(boolean allowConflicts) {
		if (allowConflicts) {
			ALLOW_CONFLICTS.set(true);
		} else {
			ALLOW_CONFLICTS.remove();
		}
	}

	public static void end() {
		ALLOW_CONFLICTS.remove();
	}

	public static boolean allowsConflicts() {
		return Boolean.TRUE.equals(ALLOW_CONFLICTS.get());
	}
}
