package cn.shopex.ecshopx.orders.service.remarkpreset;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderRemarkPreset;
import cn.shopex.ecshopx.orders.mapper.OrderRemarkPresetMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class OrderRemarkPresetAdminService {

	private static final int MAX_CONTENT_CODE_POINTS = 150;
	private static final DateTimeFormatter DT_FMT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private final OrderRemarkPresetMapper mapper;
	private final OrderRemarkPresetLangSupport langSupport;

	public OrderRemarkPresetAdminService(
			OrderRemarkPresetMapper mapper, OrderRemarkPresetLangSupport langSupport) {
		this.mapper = mapper;
		this.langSupport = langSupport;
	}

	public Map<String, Object> list(
			long companyId, String keyword, int page, int pageSize, String rawLang) {
		int safePage = Math.max(page, 1);
		int safePageSize = pageSize <= 0 ? 10 : Math.min(pageSize, 200);
		String lang = langSupport.resolveLang(rawLang);
		List<ResolvedRow> resolved = loadAllResolved(companyId, lang);

		String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
		List<ResolvedRow> filtered =
				needle.isEmpty()
						? resolved
						: resolved.stream()
								.filter(r -> r.effectiveContent().toLowerCase(Locale.ROOT).contains(needle))
								.toList();

		int total = filtered.size();
		int from = Math.min((safePage - 1) * safePageSize, total);
		int to = Math.min(from + safePageSize, total);
		List<Map<String, Object>> pageItems = new ArrayList<>(to - from);
		for (int i = from; i < to; i++) {
			pageItems.add(toListItemMap(filtered.get(i)));
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("list", pageItems);
		out.put("total_count", total);
		return out;
	}

	public List<Map<String, Object>> options(long companyId, String rawLang) {
		String lang = langSupport.resolveLang(rawLang);
		List<ResolvedRow> resolved = loadAllResolved(companyId, lang);
		List<Map<String, Object>> out = new ArrayList<>(resolved.size());
		for (ResolvedRow r : resolved) {
			if (!StringUtils.hasText(r.effectiveContent())) {
				continue;
			}
			Map<String, Object> item = new LinkedHashMap<>();
			item.put("id", r.entity().getId());
			item.put("content", r.effectiveContent());
			item.put("sort", r.entity().getSort());
			out.add(item);
		}
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> create(long companyId, String rawContent, String rawLang) {
		String content = validateContent(rawContent);
		String lang = langSupport.resolveLang(rawLang);
		List<ResolvedRow> existing = loadAllResolved(companyId, lang);
		assertUniqueContent(existing, content, null);

		int nextSort =
				existing.stream()
								.map(r -> r.entity().getSort())
								.filter(s -> s != null)
								.mapToInt(Integer::intValue)
								.max()
								.orElse(0)
						+ 1;

		LocalDateTime now = LocalDateTime.now();
		OrderRemarkPreset entity = new OrderRemarkPreset();
		entity.setCompanyId(companyId);
		entity.setContent(langSupport.isDefaultLang(lang) ? content : "");
		entity.setSort(nextSort);
		entity.setCreatedAt(now);
		entity.setUpdatedAt(now);
		mapper.insert(entity);

		langSupport.saveContent(companyId, entity.getId(), content, lang);
		return toListItemMap(new ResolvedRow(entity, content));
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> update(long companyId, long id, String rawContent, String rawLang) {
		String content = validateContent(rawContent);
		String lang = langSupport.resolveLang(rawLang);
		List<ResolvedRow> all = loadAllResolved(companyId, lang);
		ResolvedRow target =
				all.stream()
						.filter(r -> r.entity().getId() != null && r.entity().getId() == id)
						.findFirst()
						.orElseThrow(() -> new ResourceException("订单备注预设不存在"));

		assertUniqueContent(all, content, id);

		LocalDateTime now = LocalDateTime.now();
		if (langSupport.isDefaultLang(lang)) {
			mapper.update(
					null,
					new LambdaUpdateWrapper<OrderRemarkPreset>()
							.eq(OrderRemarkPreset::getCompanyId, companyId)
							.eq(OrderRemarkPreset::getId, id)
							.set(OrderRemarkPreset::getContent, content)
							.set(OrderRemarkPreset::getUpdatedAt, now));
			target.entity().setContent(content);
			target.entity().setUpdatedAt(now);
		}
		langSupport.updateContent(companyId, id, content, lang);
		return toListItemMap(new ResolvedRow(target.entity(), content));
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> delete(long companyId, long id) {
		OrderRemarkPreset existing =
				mapper.selectOne(
						new LambdaQueryWrapper<OrderRemarkPreset>()
								.eq(OrderRemarkPreset::getCompanyId, companyId)
								.eq(OrderRemarkPreset::getId, id)
								.last("LIMIT 1"));
		if (existing == null) {
			throw new ResourceException("订单备注预设不存在");
		}
		mapper.deleteById(id);
		langSupport.deleteAllLangs(companyId, id);
		return Map.of("status", true);
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> move(long companyId, long id, String direction) {
		String dir = direction == null ? "" : direction.trim().toLowerCase(Locale.ROOT);
		if (!"up".equals(dir) && !"down".equals(dir)) {
			throw new ResourceException("排序方向无效");
		}
		List<OrderRemarkPreset> ordered = selectOrderedEntities(companyId);
		int index = -1;
		for (int i = 0; i < ordered.size(); i++) {
			if (ordered.get(i).getId() != null && ordered.get(i).getId() == id) {
				index = i;
				break;
			}
		}
		if (index < 0) {
			throw new ResourceException("订单备注预设不存在");
		}
		int neighborIndex = "up".equals(dir) ? index - 1 : index + 1;
		if (neighborIndex < 0 || neighborIndex >= ordered.size()) {
			return Map.of("status", true);
		}
		OrderRemarkPreset current = ordered.get(index);
		OrderRemarkPreset neighbor = ordered.get(neighborIndex);
		int currentSort = current.getSort() == null ? index + 1 : current.getSort();
		int neighborSort = neighbor.getSort() == null ? neighborIndex + 1 : neighbor.getSort();
		if (currentSort == neighborSort) {
			neighborSort = "up".equals(dir) ? currentSort - 1 : currentSort + 1;
		}
		LocalDateTime now = LocalDateTime.now();
		mapper.update(
				null,
				new LambdaUpdateWrapper<OrderRemarkPreset>()
						.eq(OrderRemarkPreset::getCompanyId, companyId)
						.eq(OrderRemarkPreset::getId, current.getId())
						.set(OrderRemarkPreset::getSort, neighborSort)
						.set(OrderRemarkPreset::getUpdatedAt, now));
		mapper.update(
				null,
				new LambdaUpdateWrapper<OrderRemarkPreset>()
						.eq(OrderRemarkPreset::getCompanyId, companyId)
						.eq(OrderRemarkPreset::getId, neighbor.getId())
						.set(OrderRemarkPreset::getSort, currentSort)
						.set(OrderRemarkPreset::getUpdatedAt, now));
		return Map.of("status", true);
	}

	private String validateContent(String rawContent) {
		String trimmed = rawContent == null ? "" : rawContent.trim();
		if (trimmed.isEmpty()) {
			throw new ResourceException("备注内容必填");
		}
		if (trimmed.codePointCount(0, trimmed.length()) > MAX_CONTENT_CODE_POINTS) {
			throw new ResourceException("字数请不要超过150个！");
		}
		return trimmed;
	}

	private void assertUniqueContent(
			List<ResolvedRow> existing, String candidate, Long excludeId) {
		for (ResolvedRow r : existing) {
			if (excludeId != null && excludeId.equals(r.entity().getId())) {
				continue;
			}
			if (candidate.equals(r.effectiveContent())) {
				throw new ResourceException("该备注预设已存在");
			}
		}
	}

	private List<OrderRemarkPreset> selectOrderedEntities(long companyId) {
		List<OrderRemarkPreset> rows =
				mapper.selectList(
						new LambdaQueryWrapper<OrderRemarkPreset>()
								.eq(OrderRemarkPreset::getCompanyId, companyId)
								.orderByAsc(OrderRemarkPreset::getSort)
								.orderByAsc(OrderRemarkPreset::getId));
		return rows == null ? List.of() : rows;
	}

	private List<ResolvedRow> loadAllResolved(long companyId, String resolvedLang) {
		List<OrderRemarkPreset> rows = selectOrderedEntities(companyId);
		if (rows.isEmpty()) {
			return List.of();
		}
		List<Long> ids = rows.stream().map(OrderRemarkPreset::getId).toList();
		Map<Long, String> overrides = langSupport.loadContentOverrides(companyId, ids, resolvedLang);
		List<ResolvedRow> out = new ArrayList<>(rows.size());
		for (OrderRemarkPreset r : rows) {
			String override = overrides.get(r.getId());
			String effective = StringUtils.hasText(override) ? override : (r.getContent() == null ? "" : r.getContent());
			out.add(new ResolvedRow(r, effective));
		}
		return out;
	}

	private static Map<String, Object> toListItemMap(ResolvedRow row) {
		OrderRemarkPreset e = row.entity();
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", e.getId());
		map.put("content", row.effectiveContent());
		map.put("sort", e.getSort());
		map.put("created_at", e.getCreatedAt() == null ? "" : DT_FMT.format(e.getCreatedAt()));
		map.put("updated_at", e.getUpdatedAt() == null ? "" : DT_FMT.format(e.getUpdatedAt()));
		return map;
	}

	private record ResolvedRow(OrderRemarkPreset entity, String effectiveContent) {}
}