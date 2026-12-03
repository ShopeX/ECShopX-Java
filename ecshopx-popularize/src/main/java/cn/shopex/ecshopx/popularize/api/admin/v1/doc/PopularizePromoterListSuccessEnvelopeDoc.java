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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取推广员列表成功信封（**标准 ApiResult**，PromoterController.getPromoterList:630）。
 * data 双形态：
 * ① OBJECT_WRAPPER（常规）：恒 5 键 total_count/list/filter/countDataShopList/datapass_block；
 * ② **pathSource 同时含 popularizedata 与 (sellers 或 shopadmin) → data 直接为空数组 []**
 * （LIST_BROKERAGE_ROWS，countDataShopList 当前实现恒空）。
 * 行见 PopularizePromoterListRow（上限 83 键）。created DESC，DB 分页 LIMIT offset,size；
 * **SQL WHERE 仅 company_id+is_promoter=1+members 存在+user_id IN+identity_id**——
 * store_status/time_start_begin/time_start_end 只进 filter 快照，不参与 SQL 过滤（当前实现）。
 * 副作用：无（只读 + 批量 lookup）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="popularize.promoter.list.get")。
 */
@Schema(name = "PopularizePromoterListSuccessEnvelope")
public class PopularizePromoterListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "常规为对象（恒 5 键，见 PopularizePromoterListData）；popularizedata+sellers/shopadmin 组合时为空数组 []",
			oneOf = {PopularizePromoterListDataDoc.class})
	public Object data;

	@Schema(name = "PopularizePromoterListData", description = "OBJECT_WRAPPER 形态（恒 5 键）")
	public static class PopularizePromoterListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "推广员行数组（上限 83 键；无数据 []）")
		public List<PopularizePromoterListRowDoc> list;

		@Schema(description = "查询条件快照（固定键 + 条件键；不含 mobile/username/identity_name 原值）")
		public PopularizePromoterListFilterSnapshotDoc filter;

		@Schema(description = "店铺维度统计数组（**当前实现恒 []**）")
		public List<Object> countDataShopList;

		@Schema(description = "数据屏蔽标记（0/1；x-datapass-block 属性优先 query 兜底，真值→1 并掩码 mobile/pmobile/username）", example = "0")
		public Integer datapass_block;
	}

	@Schema(name = "PopularizePromoterListFilterSnapshot")
	public static class PopularizePromoterListFilterSnapshotDoc {

		@Schema(description = "公司 ID（恒在）", example = "1")
		public Long company_id;

		@Schema(description = "是否推广员（恒在，固定 1）", example = "1")
		public Integer is_promoter;

		@Schema(
				description = "【条件键】归一后的会员 ID 过滤（mobile/username 解析交集、业务员 gate 集合；查无 → [-1]；Long 或 Long 数组）",
				example = "[-1]")
		public Object user_id;

		@Schema(description = "【条件键：store_status 非空白】开店状态原值（仅快照，不参与 SQL）", example = "1")
		public String shop_status;

		@Schema(description = "【条件键：time_start_begin 非空白】创建时间下界原值（仅快照，不参与 SQL）", example = "2026-12-01")
		@com.fasterxml.jackson.annotation.JsonProperty("created|>=")
		public String created_ge;

		@Schema(description = "【条件键：time_start_begin 非空白】创建时间上界原值（time_start_end 缺失 → 空串；仅快照）", example = "2026-12-04")
		@com.fasterxml.jackson.annotation.JsonProperty("created|<=")
		public String created_le;

		@Schema(description = "【条件键：identity_name 非空白】解析后的身份 ID（同名身份取最大 id；查无 → -1）", example = "1")
		public Long identity_id;
	}
}