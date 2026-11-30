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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动企业行为统计行（ActivityEnterpriseBehaviorStatsService.loadEnterpriseStatsForActivity:61-91）。
 * 恒 7 键：5 统计键（scan_count/scan_user_count/passphrase_verify_user_count/bind_user_count/order_user_count，Integer 缺省 0）
 * + enterprise_id（Long）+ enterprise（嵌套 {id,name,enterprise_sn}，企业缺失则 null）。
 */
@Schema(name = "ActivityEnterpriseStatsRow", description = "活动企业行为统计行（恒 7 键）")
public class ActivityEnterpriseStatsRowDoc {

	@Schema(description = "扫码次数（缺省 0）", example = "0")
	public Integer scan_count;

	@Schema(description = "扫码用户数（缺省 0）", example = "0")
	public Integer scan_user_count;

	@Schema(description = "口令验证用户数（缺省 0）", example = "0")
	public Integer passphrase_verify_user_count;

	@Schema(description = "绑定用户数（缺省 0）", example = "0")
	public Integer bind_user_count;

	@Schema(description = "下单用户数（缺省 0）", example = "0")
	public Integer order_user_count;

	@Schema(description = "企业 ID", example = "1")
	public Long enterprise_id;

	@Schema(description = "企业信息（企业缺失则 null）", nullable = true)
	public ActivityEnterpriseStatsEnterpriseDoc enterprise;

	@Schema(name = "ActivityEnterpriseStatsEnterprise")
	public static class ActivityEnterpriseStatsEnterpriseDoc {

		@Schema(description = "企业 ID", example = "1")
		public Long id;

		@Schema(description = "企业名称", example = "示例企业")
		public String name;

		@Schema(description = "企业编号", example = "ENT001")
		public String enterprise_sn;
	}
}