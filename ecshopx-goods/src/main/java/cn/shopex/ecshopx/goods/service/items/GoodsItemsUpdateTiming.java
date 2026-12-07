/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.service.items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PUT {@code /goods/items/{id}} 分段耗时（ThreadLocal）。
 *
 * <p>测试环境排查超时时 grep 一行：{@code [goods-items-update-timing]}。
 */
public final class GoodsItemsUpdateTiming {

	public static final String LOG_MARKER = "[goods-items-update-timing]";

	/** 与 timing 独立 grep；请求未结束时也能看到最后一段 phase_done。 */
	public static final String PROGRESS_MARKER = "[goods-items-update-progress]";

	private static final Logger log = LoggerFactory.getLogger(GoodsItemsUpdateTiming.class);
	private static final ThreadLocal<Session> SESSION = new ThreadLocal<>();

	private GoodsItemsUpdateTiming() {}

	public static void begin(long companyId, long pathItemId, Boolean presaleEnabledHint) {
		endQuietly();
		SESSION.set(new Session(companyId, pathItemId, presaleEnabledHint, System.nanoTime()));
		log.info(
				"{} PUT_start companyId={} itemId={} presaleHint={}",
				PROGRESS_MARKER,
				companyId,
				pathItemId,
				presaleEnabledHint);
		mark("begin");
	}

	public static void mark(String phase) {
		Session s = SESSION.get();
		if (s == null) {
			return;
		}
		long now = System.nanoTime();
		if (s.lastPhase != null) {
			long segMs = (now - s.lastMarkNanos) / 1_000_000L;
			s.segments.add(new Segment(s.lastPhase, segMs));
			log.info(
					"{} phase_done={} durationMs={} companyId={} itemId={} next={}",
					PROGRESS_MARKER,
					s.lastPhase,
					segMs,
					s.companyId,
					s.pathItemId,
					phase);
			if (segMs >= 3_000L) {
				log.warn(
						"{} SLOW_SEGMENT companyId={} itemId={} phase={} durationMs={}",
						LOG_MARKER,
						s.companyId,
						s.pathItemId,
						s.lastPhase,
						segMs);
			}
		}
		s.lastPhase = phase;
		s.lastMarkNanos = now;
	}

	public static void end() {
		Session s = SESSION.get();
		if (s == null) {
			return;
		}
		try {
			long end = System.nanoTime();
			if (s.lastPhase != null) {
				s.segments.add(segment(s.lastPhase, s.lastMarkNanos, end));
			}
			long totalMs = (end - s.startNanos) / 1_000_000L;
			log.info(
					"{} companyId={} itemId={} presaleHint={} totalMs={} trail={}",
					LOG_MARKER,
					s.companyId,
					s.pathItemId,
					s.presaleEnabledHint,
					totalMs,
					formatTrail(s.segments, s.startNanos, end));
		} finally {
			SESSION.remove();
		}
	}

	public static void endQuietly() {
		SESSION.remove();
	}

	private static Segment segment(String name, long fromNanos, long toNanos) {
		return new Segment(name, (toNanos - fromNanos) / 1_000_000L);
	}

	private static String formatTrail(List<Segment> segments, long startNanos, long endNanos) {
		Map<String, Long> byName = new LinkedHashMap<>();
		for (Segment seg : segments) {
			byName.merge(seg.name, seg.durationMs, Long::sum);
		}
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, Long> e : byName.entrySet()) {
			if (!sb.isEmpty()) {
				sb.append(" | ");
			}
			sb.append(e.getKey()).append('=').append(e.getValue()).append("ms");
		}
		long accounted = byName.values().stream().mapToLong(Long::longValue).sum();
		long totalMs = (endNanos - startNanos) / 1_000_000L;
		long gap = totalMs - accounted;
		if (gap > 1L) {
			if (!sb.isEmpty()) {
				sb.append(" | ");
			}
			sb.append("(unmarked)=").append(gap).append("ms");
		}
		return sb.toString();
	}

	private static final class Session {
		final long companyId;
		final long pathItemId;
		final Boolean presaleEnabledHint;
		final long startNanos;
		final List<Segment> segments = new ArrayList<>();
		String lastPhase;
		long lastMarkNanos;

		Session(long companyId, long pathItemId, Boolean presaleEnabledHint, long startNanos) {
			this.companyId = companyId;
			this.pathItemId = pathItemId;
			this.presaleEnabledHint = presaleEnabledHint;
			this.startNanos = startNanos;
			this.lastMarkNanos = startNanos;
		}
	}

	private record Segment(String name, long durationMs) {}
}