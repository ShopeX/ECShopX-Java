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

package cn.shopex.ecshopx.kaquan.service.discount;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.common.mybatis.metadata.MpMetadataAnnotationHandler;
import cn.shopex.ecshopx.kaquan.domain.DiscountCards;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ECX-11449 / ECX-11770: store_self must match self-operated (,0,) and platform all-shops ("," / "" / NULL),
 * without reverting to the catch-all %%,%% pattern that matched shop-specific cards like ,88,.
 */
class DiscountCardsAdminListFilterBuilderStoreSelfTest {

	private static final long NOW = 1789969492L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		Configuration configuration = new MybatisConfiguration();
		GlobalConfigUtils.getGlobalConfig(configuration).setAnnotationHandler(new MpMetadataAnnotationHandler());
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), DiscountCards.class);
	}

	private static LambdaQueryWrapper<DiscountCards> wrapperFor(Map<String, Object> merged) {
		return new DiscountCardsAdminListFilterBuilder().build(127L, merged, "menu", 0L, NOW);
	}

	private static String sqlFor(Map<String, Object> merged) {
		return wrapperFor(merged).getTargetSql();
	}

	private static String paramSqlFor(Map<String, Object> merged) {
		LambdaQueryWrapper<DiscountCards> w = wrapperFor(merged);
		return w.getSqlSegment() + " | " + String.valueOf(w.getParamNameValuePairs());
	}

	@Test
	@DisplayName("store_self=true：括号 OR 匹配 ,0, 与全门店 ,/空串/NULL，不使用通配 %%,%%")
	void storeSelfMatchesZeroAndEmptyDistributorInParenthesizedOr() {
		LambdaQueryWrapper<DiscountCards> w = wrapperFor(Map.of("store_self", "true", "date_status", "2"));
		String sql = w.getTargetSql();
		var values = w.getParamNameValuePairs().values();

		assertThat(sql).contains(
				"AND (distributor_id LIKE ? OR distributor_id = ? OR distributor_id = ? OR distributor_id IS NULL)");
		assertThat(values).contains("%,0,%", ",", "");
		assertThat(sql + " " + values).doesNotContain("%%,%%");
	}

	@Test
	@DisplayName("store_self 未开：按 distributor_id 精确店过滤")
	void withoutStoreSelfUsesShopId() {
		String params = paramSqlFor(Map.of("distributor_id", "88"));
		assertThat(params).contains(",88,");
		assertThat(params).doesNotContain(",0,");
	}
}
