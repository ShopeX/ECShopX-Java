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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取店铺简易列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({list,total_count})}，
 * DistributorController:1409-1410），对应 {@code DistributorEasyListQueryService.buildEasyList} → {@code toEasyRow}（行恒 13 键）。
 * data 恒 2 键 list + total_count（Integer，countByFilter 全量计数）；按公司 + 店铺 scope（distributor_id/distributorIds/tag_id/JWT 关联）
 * + is_valid/name/province/city/area/mobile 过滤；page/pageSize 分页（pageSize≤0 全量）；无匹配/scope 空 → {list:[],total_count:0}。
 * 字段类型证据：distribution {@code Distributor} 域；toEasyRow 对 String 字段缺省 ""、distributor_id/parent 缺省 0、is_distributor/is_default 转 Boolean。
 */
@Schema(name = "DistributionEasyListSuccessEnvelope")
public class DistributionEasyListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "简易列表结果（list + total_count 两键）")
	public DistributionEasyListDataDoc data;

	@Schema(name = "DistributionEasyListData")
	public static class DistributionEasyListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = DistributionEasyListRowDoc.class),
				arraySchema = @Schema(description = "店铺简易行（13 键；无匹配为 []）"))
		public List<DistributionEasyListRowDoc> list;

		@Schema(description = "匹配总数（全量计数）", example = "1")
		public Integer total_count;
	}

	@Schema(name = "DistributionEasyListRow", description = "店铺简易行（恒 13 键）")
	public static class DistributionEasyListRowDoc {

		@Schema(description = "地址（缺省空串）", example = "上海市")
		public String address;

		@Schema(description = "店铺名称（缺省空串）", example = "张三店铺")
		public String name;

		@Schema(description = "店铺编码（缺省空串）", example = "SC001")
		public String shop_code;

		@Schema(description = "手机号（缺省空串）", example = "13800000000")
		public String mobile;

		@Schema(description = "联系人（缺省空串）", example = "张三")
		public String contact;

		@Schema(description = "店铺（分销员）ID（缺省 0）", example = "1")
		public Long distributor_id;

		@Schema(description = "店铺 logo（可 null）", nullable = true)
		public String logo;

		@Schema(description = "营业时间（缺省空串）", example = "09:00-21:00")
		public String hour;

		@Schema(description = "父店铺 ID（shop_id，缺省 0）", example = "0")
		public Long parent_distributor_id;

		@Schema(description = "经度（缺省空串）", example = "121.47")
		public String lng;

		@Schema(description = "纬度（缺省空串）", example = "31.23")
		public String lat;

		@Schema(description = "是否分销员（Boolean，缺省 true）", example = "true")
		public Boolean is_distributor;

		@Schema(description = "是否默认店铺（Boolean，is_default!=0）", example = "false")
		public Boolean is_default;
	}
}