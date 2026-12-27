package com.pedrojm96.core.cache;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import com.pedrojm96.core.CoreUtils;

/**
 * Cache en memoria con TTL, lectura O(1) no bloqueante, refresco asincrono
 * protegido contra estampidas ({@link AtomicBoolean}) y entrega de callbacks en el hilo principal.
 *
 * @param <T> tipo de valor almacenado
 * @author PedroJM96
 * @version 1.0
 */
public class CoreAsyncTtlCache<T> {

	private final Plugin plugin;
	private final long ttlMillis;
	private final Supplier<T> loader;
	private final AtomicBoolean refreshing = new AtomicBoolean(false);
	private final Queue<Consumer<T>> pendingCallbacks = new ConcurrentLinkedQueue<Consumer<T>>();

	private volatile T cachedValue;
	private volatile long lastLoadedAt;
	private volatile boolean hasValue;

	public CoreAsyncTtlCache(Plugin plugin, long ttlMillis, Supplier<T> loader) {
		this.plugin = Objects.requireNonNull(plugin, "plugin cannot be null");
		this.ttlMillis = Math.max(0L, ttlMillis);
		this.loader = Objects.requireNonNull(loader, "loader cannot be null");
		this.cachedValue = null;
		this.lastLoadedAt = 0L;
		this.hasValue = false;
	}

	public CoreAsyncTtlCache(Plugin plugin, long ttlMillis, Supplier<T> loader, T initialValue) {
		this(plugin, ttlMillis, loader);
		this.cachedValue = initialValue;
		this.lastLoadedAt = System.currentTimeMillis();
		this.hasValue = true;
	}

	/**
	 * Lectura O(1) no bloqueante. Si el valor no existe o expiro, dispara un refresco asincrono
	 * en segundo plano y devuelve inmediatamente el ultimo valor disponible (o {@code null}).
	 */
	public T get() {
		if (!this.hasValue || isExpired()) {
			refreshAsync();
		}
		return this.cachedValue;
	}

	/**
	 * Igual que {@link #get()}, devolviendo {@code defaultValue} si aun no hay valor cargado.
	 */
	public T getOrDefault(T defaultValue) {
		T value = get();
		return (value != null) ? value : defaultValue;
	}

	/**
	 * Devuelve el valor actual sin disparar refresco.
	 */
	public T peek() {
		return this.cachedValue;
	}

	/**
	 * Obtiene el valor de forma asincrona y lo entrega en el hilo principal.
	 * Si ya existe un valor vigente, ejecuta el callback inmediatamente en el hilo principal.
	 */
	public void getAsync(final Consumer<T> callback) {
		if (callback == null) {
			if (!this.hasValue || isExpired()) {
				refreshAsync();
			}
			return;
		}
		if (this.hasValue && !isExpired()) {
			final T snapshot = this.cachedValue;
			CoreUtils.runSync(this.plugin, new Runnable() {
				@Override
				public void run() {
					callback.accept(snapshot);
				}
			});
			return;
		}
		refreshAsync(callback);
	}

	/**
	 * Dispara un refresco asincrono en segundo plano si no hay uno ya en curso.
	 */
	public void refreshAsync() {
		refreshAsync(null);
	}

	/**
	 * Dispara un refresco asincrono (protegido contra stampede con {@link AtomicBoolean})
	 * y ejecuta todos los callbacks pendientes en el hilo principal al completar.
	 */
	public void refreshAsync(Consumer<T> onComplete) {
		if (onComplete != null) {
			this.pendingCallbacks.add(onComplete);
		}
		if (!this.plugin.isEnabled()) {
			this.pendingCallbacks.clear();
			return;
		}
		if (!this.refreshing.compareAndSet(false, true)) {
			return;
		}
		try {
			Bukkit.getScheduler().runTaskAsynchronously(this.plugin, new Runnable() {
				@Override
				public void run() {
					T loaded = null;
					boolean succeeded = false;
					try {
						loaded = loader.get();
						succeeded = true;
					} catch (Throwable ignored) {
						succeeded = false;
					} finally {
						final T result = loaded;
						final boolean updated = succeeded;
						if (plugin.isEnabled()) {
							CoreUtils.runSync(plugin, new Runnable() {
								@Override
								public void run() {
									if (updated) {
										cachedValue = result;
										lastLoadedAt = System.currentTimeMillis();
										hasValue = true;
									}
									refreshing.set(false);
									drainCallbacks(updated ? result : cachedValue);
								}
							});
						} else {
							refreshing.set(false);
							pendingCallbacks.clear();
						}
					}
				}
			});
		} catch (RuntimeException e) {
			this.refreshing.set(false);
			this.pendingCallbacks.clear();
		}
	}

	private void drainCallbacks(T value) {
		Consumer<T> callback;
		while ((callback = this.pendingCallbacks.poll()) != null) {
			try {
				callback.accept(value);
			} catch (RuntimeException ignored) {
				// No interrumpir callbacks restantes.
			}
		}
	}

	public boolean isExpired() {
		if (!this.hasValue) {
			return true;
		}
		return (System.currentTimeMillis() - this.lastLoadedAt) >= this.ttlMillis;
	}

	public boolean isRefreshing() {
		return this.refreshing.get();
	}

	public boolean hasValue() {
		return this.hasValue;
	}

	public long getLastLoadedAt() {
		return this.lastLoadedAt;
	}

	public long getTtlMillis() {
		return this.ttlMillis;
	}

	public void set(T value) {
		this.cachedValue = value;
		this.lastLoadedAt = System.currentTimeMillis();
		this.hasValue = true;
	}

	public void invalidate() {
		this.lastLoadedAt = 0L;
	}

	public void clear() {
		this.cachedValue = null;
		this.lastLoadedAt = 0L;
		this.hasValue = false;
		this.pendingCallbacks.clear();
	}
}
