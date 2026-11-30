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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；salesperson_workwechat 分支 data（JWT source=salesperson_workwechat）。
 * 端口实现由 ecshopx.thirdparty.marketing-center.operator-salesperson-info.http-enabled 选择：
 * 缺省/false → NoOp 恒空 map，调用方仅补 logintype，data 仅 {logintype}；
 * true → 签名表单 POST 营销中心 basics.salesperson.info，失败/未配置/未找到亦回落空 map。
 * mobile 非空时脱敏（DataMasking.maskMobile：前 3 位 + ****** + 第 10 位起尾段，11 位手机号 → 138******00）。
 */
@Schema(
		name = "CompanysOperatorGetInfoSalesperson",
		description = "导购（企业微信）信息；NoOp/远端失败时仅 logintype 一键")
public class CompanysOperatorGetInfoSalespersonDoc {

	@Schema(description = "租户 ID（回显 JWT company_id；仅 HTTP 实现成功时出现）", example = "100")
	public Long company_id;

	@Schema(description = "企业微信成员 ID（远端 work_userid 字符串化；缺省空串）")
	public String work_userid;

	@Schema(description = "手机号（远端原值，非空时脱敏为 138******00 形态；可 null）", example = "138******00")
	public Object mobile;

	@Schema(description = "特殊身份（远端 special_identity 原样透传；可 null）")
	public Object special_identity;

	@Schema(description = "头像（远端 salesperson_avatar 原样；可 null）")
	public Object head_portrait;

	@Schema(description = "导购姓名（远端 salesperson_name 原样；可 null）")
	public Object username;

	@Schema(
			description =
					"店铺 ID 列表（恒出现）：远端 stores 行（store_bn 非空）原样透传全部字符串键，"
							+ "store_bn 匹配 distribution_distributor.shop_code 时注入 distributor_id（Long）；"
							+ "无可用 stores 时至多一条合成种子行 {distributor_id, store_name}（首个有效店铺），无有效店铺为 []",
			example = "[{\"distributor_id\":129,\"store_bn\":\"S129\",\"store_name\":\"示例门店\"}]")
	@ArraySchema(schema = @Schema(type = "object"))
	public List<Object> distributor_ids;

	@Schema(description = "店铺区域分组（远端 groups 为 List 时原样，否则 []）")
	@ArraySchema(schema = @Schema(type = "object"))
	public List<Object> shop_area_ids;

	@Schema(description = "登录类型，固定 salesperson_workwechat（NoOp/失败时 data 仅本键）", example = "salesperson_workwechat")
	public String logintype;

	@Schema(description = "有效店铺明细（仅 is_app 真值时出现；元素见 CompanysOperatorGetInfoSalespersonDistributor）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorGetInfoSalespersonDistributorDoc.class))
	public List<Object> distributors;

	@Schema(name = "CompanysOperatorGetInfoSalespersonDistributor")
	public static class CompanysOperatorGetInfoSalespersonDistributorDoc {

		@Schema(description = "店铺 ID", example = "129")
		public Long distributor_id;

		@Schema(description = "店铺名称（trim；空白归空串）", example = "示例门店")
		public String name;

		@Schema(description = "店铺编码（trim；null 归空串）", example = "S129")
		public String shop_code;

		@Schema(description = "店铺 logo（原样；可 null）")
		public String logo;

		@Schema(description = "是否平台自营，本分支恒 false", example = "false")
		public Boolean is_center;
	}
}