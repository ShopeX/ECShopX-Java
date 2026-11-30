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
 * 仅 OpenAPI 文档；店铺白名单列表行（按 mobile 分组聚合，DistributorWhiteListListService:56-65 →
 * DistributorWhiteListExportQueryService.listGroupedByMobilePage:82-103）。恒 7 键：
 * id/company_id/created/updated 来自聚合 MIN/MAX（Long）；mobile/username 空值兜底 ""；
 * distributor_info 为该 mobile 关联店铺数组（每元素 name/shop_code/distributor_id，店铺缺失则跳过）。
 */
@Schema(name = "DistributionWhiteListGetRow")
public class DistributionWhiteListGetRowDoc {

	@Schema(description = "白名单记录 ID（分组内 MIN(id)）", example = "1")
	public Long id;

	@Schema(description = "公司 ID（分组内 MIN(company_id)）", example = "1")
	public Long company_id;

	@Schema(description = "创建时间（Unix 秒，分组内 MIN(created)）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒，分组内 MAX(updated)）", example = "1700000000")
	public Long updated;

	@Schema(description = "手机号（分组键；空值兜底 \"\"）", example = "13800000000")
	public String mobile;

	@Schema(description = "用户名（分组内 MAX(username)；空值兜底 \"\"）", example = "张三")
	public String username;

	@ArraySchema(
			schema = @Schema(implementation = DistributionWhiteListGetDistributorInfoDoc.class),
			arraySchema = @Schema(description = "该手机号关联的店铺数组（店铺缺失则跳过）"))
	public List<DistributionWhiteListGetDistributorInfoDoc> distributor_info;

	@Schema(name = "DistributionWhiteListGetDistributorInfo")
	public static class DistributionWhiteListGetDistributorInfoDoc {

		@Schema(description = "店铺名称（空值兜底 \"\"）", example = "示例店铺")
		public String name;

		@Schema(description = "店铺编码（空值兜底 \"\"）", example = "SHOP001")
		public String shop_code;

		@Schema(description = "店铺（分销员）ID", example = "1")
		public Long distributor_id;
	}
}