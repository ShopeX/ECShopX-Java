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

package cn.shopex.ecshopx.goods.search.index;

import cn.shopex.ecshopx.goods.search.SearchEsProperties;
import cn.shopex.ecshopx.goods.search.synonym.SearchSynonymSetNames;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 商品搜索索引 mapping 与 alias 管理。
 *
 * <p>{@code activities[]} 仅收录秒杀/限时特惠/拼团改价活动（见 ES 搜索设计 §5.3）。
 */
@Service
public class GoodsSearchMappingService {

	private static final Logger log = LoggerFactory.getLogger(GoodsSearchMappingService.class);

	private static final ObjectMapper JSON = new ObjectMapper();

	private final ElasticsearchClient client;

	private final SearchEsProperties properties;

	private final AtomicBoolean runtimePresaleMappingApplied = new AtomicBoolean(false);

	public GoodsSearchMappingService(ElasticsearchClient client, SearchEsProperties properties) {
		this.client = client;
		this.properties = properties;
	}

	/** 返回索引 {@code mappings} 段 JSON 形状（单测契约）。 */
	public Map<String, Object> buildMappingsPayload() {
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("properties", buildProperties());
		return root;
	}

	public void createIndex(String physicalIndex) throws IOException {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("settings", buildIndexSettings());
		body.put("mappings", buildMappingsPayload());
		String json = toJson(body);
		client.indices().create(b -> b.index(physicalIndex).withJson(new StringReader(json)));
	}

	public void putAlias(String physicalIndex) throws IOException {
		String aliasName = GoodsSearchIndexNames.alias(properties);
		client.indices().putAlias(a -> a.index(physicalIndex).name(aliasName));
	}

	/** 读写 alias 是否已存在。 */
	public boolean aliasExists() throws IOException {
		String aliasName = GoodsSearchIndexNames.alias(properties);
		return client.indices().existsAlias(e -> e.name(aliasName)).value();
	}

	/**
	 * 确保 alias 可写：不存在时创建物理索引并挂上 alias，返回可 bulk 的索引名（alias 名）。
	 */
	public String ensureWritableAlias() throws IOException {
		String aliasName = GoodsSearchIndexNames.alias(properties);
		if (aliasExists()) {
			ensurePresaleFieldsOnWritableAlias();
			return aliasName;
		}
		String physicalIndex = GoodsSearchIndexNames.physicalIndex(System.currentTimeMillis());
		createIndex(physicalIndex);
		putAlias(physicalIndex);
		runtimePresaleMappingApplied.set(true);
		return aliasName;
	}

	/**
	 * 老索引在 ECX-10653 预售字段接入前已创建时，补齐 {@code presale_*} mapping，避免 bulk 因未知/严格字段被拒。
	 */
	public void ensurePresaleFieldsOnWritableAlias() throws IOException {
		if (!properties.isEnabled()) {
			return;
		}
		if (!runtimePresaleMappingApplied.compareAndSet(false, true)) {
			return;
		}
		if (!aliasExists()) {
			runtimePresaleMappingApplied.set(false);
			return;
		}
		String aliasName = GoodsSearchIndexNames.alias(properties);
		Set<String> indices = client.indices().getAlias(g -> g.name(aliasName)).result().keySet();
		if (indices.isEmpty()) {
			runtimePresaleMappingApplied.set(false);
			return;
		}
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("properties", presaleFieldProperties());
		String json = toJson(body);
		for (String index : indices) {
			try {
				client.indices().putMapping(p -> p.index(index).withJson(new StringReader(json)));
			} catch (IOException e) {
				runtimePresaleMappingApplied.set(false);
				throw e;
			}
		}
		log.info("goods search index presale mapping applied alias={} indices={}", aliasName, indices);
	}

	/**
	 * 原子切换 alias：从已绑定该 alias 的物理索引移除，再挂到 {@code physicalIndex}。
	 */
	public void switchAlias(String physicalIndex) throws IOException {
		String aliasName = GoodsSearchIndexNames.alias(properties);
		List<String> bound = new ArrayList<>();
		if (client.indices().existsAlias(e -> e.name(aliasName)).value()) {
			bound.addAll(client.indices().getAlias(g -> g.name(aliasName)).result().keySet());
		}
		client.indices().updateAliases(u -> {
			for (String index : bound) {
				if (!physicalIndex.equals(index)) {
					u.actions(a -> a.remove(r -> r.index(index).alias(aliasName)));
				}
			}
			if (!bound.contains(physicalIndex)) {
				u.actions(a -> a.add(add -> add.index(physicalIndex).alias(aliasName)));
			}
			return u;
		});
	}

	private Map<String, Object> buildIndexSettings() {
		Map<String, Object> settings = new LinkedHashMap<>();
		settings.put("number_of_shards", 1);
		settings.put("number_of_replicas", 0);
		// pinyin ngram max_gram(20)-min_gram(2) 超过默认差 1，需显式放宽
		settings.put("index.max_ngram_diff", 18);
		settings.put("analysis", buildAnalysis());
		return settings;
	}

	/**
	 * 索引 analysis：拼音 ngram + CJK 1–2 元 ngram（补 IK 词典整词不拆单字的召回）。
	 */
	static Map<String, Object> buildAnalysis() {
		Map<String, Object> analysis = buildPinyinAnalysis();
		@SuppressWarnings("unchecked")
		Map<String, Object> tokenizer = (Map<String, Object>) analysis.computeIfAbsent("tokenizer", k -> new LinkedHashMap<>());
		tokenizer.put("goods_cjk_ngram_tokenizer", cjkNgramTokenizer());
		@SuppressWarnings("unchecked")
		Map<String, Object> analyzer = (Map<String, Object>) analysis.computeIfAbsent("analyzer", k -> new LinkedHashMap<>());
		Map<String, Object> cjk = new LinkedHashMap<>();
		cjk.put("tokenizer", "goods_cjk_ngram_tokenizer");
		analyzer.put("goods_cjk_ngram", cjk);
		return analysis;
	}

	/**
	 * 拼音字段用 keyword + ngram（非 edge）：全拼连续串「nannv…shanyue…」可被中缀「shanyue」命中；
	 * 首字母同理可被「syhw」中缀命中。查询侧仅 lowercase，整词匹配 ngram。
	 */
	static Map<String, Object> buildPinyinAnalysis() {
		Map<String, Object> ngram = new LinkedHashMap<>();
		ngram.put("type", "ngram");
		ngram.put("min_gram", 2);
		ngram.put("max_gram", 20);

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("pinyin_ngram", ngram);

		Map<String, Object> indexAnalyzer = new LinkedHashMap<>();
		indexAnalyzer.put("tokenizer", "keyword");
		indexAnalyzer.put("filter", List.of("lowercase", "pinyin_ngram"));

		Map<String, Object> searchAnalyzer = new LinkedHashMap<>();
		searchAnalyzer.put("tokenizer", "keyword");
		searchAnalyzer.put("filter", List.of("lowercase"));

		Map<String, Object> analyzer = new LinkedHashMap<>();
		analyzer.put("goods_pinyin_index", indexAnalyzer);
		analyzer.put("goods_pinyin_search", searchAnalyzer);

		Map<String, Object> analysis = new LinkedHashMap<>();
		analysis.put("filter", filter);
		analysis.put("analyzer", analyzer);
		return analysis;
	}

	/** CJK 单字/二字片：补齐 IK 词典词（如「小金」）不拆成单字的召回缺口。 */
	private static Map<String, Object> cjkNgramTokenizer() {
		Map<String, Object> tokenizer = new LinkedHashMap<>();
		tokenizer.put("type", "ngram");
		tokenizer.put("min_gram", 1);
		tokenizer.put("max_gram", 2);
		return tokenizer;
	}

	/**
	 * ES 8 可热更新的 synonym filter 定义，引用 {@link SearchSynonymSetNames} 推送的同义词集。
	 *
	 * <p>共享索引下按公司切换 analyzer 尚未接入查询路径；重建索引时可按 companyId 选用本定义。
	 */
	public static Map<String, Object> buildUpdatableSynonymFilter(long companyId) {
		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("type", "synonym");
		filter.put("synonyms_set", SearchSynonymSetNames.synonymSetId(companyId));
		filter.put("updateable", true);
		return filter;
	}

	private Map<String, Object> buildProperties() {
		Map<String, Object> props = new LinkedHashMap<>();
		props.put("company_id", scalar("long"));
		props.put("distributor_id", scalar("long"));
		props.put("default_item_id", scalar("long"));
		props.put("item_name", ikText());
		props.put("brief", ikText());
		props.put("item_name_pinyin", pinyinText());
		props.put("item_name_py", pinyinText());
		props.put("brief_pinyin", pinyinText());
		props.put("brief_py", pinyinText());
		props.put("tags_pinyin", pinyinText());
		props.put("tags_py", pinyinText());
		props.put("item_bn", scalar("keyword"));
		props.put("barcode", scalar("keyword"));
		props.put("sale_price", scalar("long"));
		props.put("market_price", scalar("long"));
		props.put("sort", scalar("long"));
		props.put("sales", scalar("long"));
		props.put("member_prices", memberPrices());
		props.put("skus", nestedSkus());
		props.put("activities", nestedActivities());
		props.put("has_stock", scalar("boolean"));
		props.put("listed_at", scalar("long"));
		props.put("tags", ikText());
		props.put("category_ids", scalar("long"));
		props.put("approve_status", scalar("keyword"));
		props.put("audit_status", scalar("keyword"));
		props.put("item_type", scalar("keyword"));
		props.put("is_gift", scalar("boolean"));
		props.put("is_default", scalar("boolean"));
		props.put("brand_id", scalar("long"));
		props.put("type", scalar("integer"));
		props.put("regions_id", scalar("keyword"));
		props.put("rebate", scalar("integer"));
		props.put("rebate_type", scalar("keyword"));
		props.put("goods_id", scalar("long"));
		props.put("store_listable", scalar("boolean"));
		props.put("item_distributor_id", scalar("long"));
		props.putAll(presaleFieldProperties());
		return props;
	}

	private static Map<String, Object> presaleFieldProperties() {
		Map<String, Object> props = new LinkedHashMap<>();
		props.put("presale_payment_in_progress", scalar("boolean"));
		props.put("presale_stock_total", scalar("long"));
		return props;
	}

	private static Map<String, Object> scalar(String type) {
		return Map.of("type", type);
	}

	/**
	 * IK 主字段（词粒度相关度）+ {@code .ngram} 子字段（1–2 元，覆盖单字召回）。
	 */
	private static Map<String, Object> ikText() {
		Map<String, Object> ngram = new LinkedHashMap<>();
		ngram.put("type", "text");
		ngram.put("analyzer", "goods_cjk_ngram");
		ngram.put("search_analyzer", "goods_cjk_ngram");

		Map<String, Object> field = new LinkedHashMap<>();
		field.put("type", "text");
		field.put("analyzer", "ik_max_word");
		field.put("search_analyzer", "ik_smart");
		field.put("fields", Map.of("ngram", ngram));
		return field;
	}

	private static Map<String, Object> pinyinText() {
		Map<String, Object> field = new LinkedHashMap<>();
		field.put("type", "text");
		field.put("analyzer", "goods_pinyin_index");
		field.put("search_analyzer", "goods_pinyin_search");
		return field;
	}

	private static Map<String, Object> memberPrices() {
		Map<String, Object> grade = Map.of("type", "flattened");
		Map<String, Object> vipGrade = Map.of("type", "flattened");
		Map<String, Object> inner = new LinkedHashMap<>();
		inner.put("grade", grade);
		inner.put("vipGrade", vipGrade);
		Map<String, Object> object = new LinkedHashMap<>();
		object.put("type", "object");
		object.put("properties", inner);
		return object;
	}

	private static Map<String, Object> nestedSkus() {
		Map<String, Object> inner = new LinkedHashMap<>();
		inner.put("sku_id", scalar("long"));
		inner.put("store", scalar("long"));
		inner.put("approve_status", scalar("keyword"));
		return nested(inner);
	}

	private static Map<String, Object> nestedActivities() {
		Map<String, Object> inner = new LinkedHashMap<>();
		inner.put("type", scalar("keyword"));
		inner.put("activity_id", scalar("long"));
		inner.put("activity_price", scalar("long"));
		inner.put("start_at", scalar("long"));
		inner.put("end_at", scalar("long"));
		inner.put("priority", scalar("integer"));
		return nested(inner);
	}

	private static Map<String, Object> nested(Map<String, Object> properties) {
		Map<String, Object> nested = new LinkedHashMap<>();
		nested.put("type", "nested");
		nested.put("properties", properties);
		return nested;
	}

	private static String toJson(Map<String, Object> body) {
		try {
			return JSON.writeValueAsString(body);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("serialize index body", e);
		}
	}
}
