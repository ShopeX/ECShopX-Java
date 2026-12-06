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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 商户类型列表成功信封（标准 ApiResult，front MerchantController.getVisibleTypeList）。
 * 证据：{@code MerchantTypeVisibleListQueryService.queryVisibleTypeListPaged}——data 恒 2 键 total_count/list；
 * parent_id>0 → 该父级下可见类型直查分页；parent_id=0 → **仅返回有可见子类的一级类型**（无子类 → 0/[]）。
 * 行恒 10 键（toApiRow；name 多语言覆盖；无 children/cur_level）。只读，无副作用。
 */
@Schema(name = "MerchantFrontTypeListSuccessEnvelope")
public class MerchantFrontTypeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（恒 2 键）")
	public MerchantFrontTypeListDataDoc data;

	@Schema(name = "MerchantFrontTypeListData")
	public static class MerchantFrontTypeListDataDoc {

		@Schema(description = "总数（parent_id=0 时为有可见子类的一级类型计数）", example = "1")
		public Long total_count;

		@Schema(description = "类型行数组（10 键；无记录 []）")
		public List<MerchantFrontTypeListRowDoc> list;
	}

	@Schema(name = "MerchantFrontTypeListRow", description = "商户类型行（恒 10 键，name 多语言）")
	public static class MerchantFrontTypeListRowDoc {

		@Schema(description = "类型 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "类型名（多语言覆盖）", example = "餐饮")
		public String name;

		@Schema(description = "父类型 ID（一级为 0）", example = "0")
		public Long parent_id;

		@Schema(description = "路径（缺省 \"0\"）", example = "0")
		public String path;

		@Schema(description = "排序（缺省 0）", example = "0")
		public Long sort;

		@Schema(description = "层级（缺省 1）", example = "1")
		public Integer level;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；null → 0）", example = "0")
		public Integer updated;

		@Schema(description = "是否显示（Integer 0/1）", example = "1")
		public Integer is_show;
	}
}
