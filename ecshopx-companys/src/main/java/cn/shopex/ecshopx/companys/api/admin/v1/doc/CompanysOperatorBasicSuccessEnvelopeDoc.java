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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取账号基本信息成功信封，对应
 * {@code ApiResult.ok(OperatorBasicUserService.getBasicUserById(id, token))}：data 恒 17 键。
 * 鉴权为 query token 与 ecshopx.common.api-token 精确比对（ForbiddenException →
 * HTTP 200 + data.status_code=403）；id 缺失/非数字/账号不存在 →「帐号不存在」200+422。
 */
@Schema(name = "CompanysOperatorBasicSuccessEnvelope")
public class CompanysOperatorBasicSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "账号基本信息（恒 17 键）")
	public CompanysOperatorBasicDataDoc data;

	@Schema(name = "CompanysOperatorBasicData")
	public static class CompanysOperatorBasicDataDoc {

		@Schema(description = "账号 ID（与 operator_id 同值，解析后的 long）", example = "3")
		public Long id;

		@Schema(description = "账号 ID（long）", example = "3")
		public Long operator_id;

		@Schema(
				description = "分销商 ID 列表（恒数组：存储 Collection/JSON 字符串解析为 long；null/空白/其他类型归 []；"
						+ "元素非法 →「分销商列表格式错误」200+422。**staff 且 regionauth_id>0 时按区域权限查询替换**）")
		public List<Long> distributor_ids;

		@Schema(
				description = "当前选中分销商 ID（仅 operator_type=distributor 时读选择记录，缺省 0；其他类型恒 0）",
				example = "0")
		public Long distributor_id;

		@Schema(
				description = "店铺 ID 列表（恒数组：解析规则同 distributor_ids；元素非法 →「店铺列表格式错误」200+422）")
		public List<Long> shop_ids;

		@Schema(description = "手机号（存储值 toString；null 归空串）", example = "13800138000")
		public String mobile;

		@Schema(description = "企业 ID（存储 company_id 转 long；null →「帐号不存在」；非数值未捕获 → 500）", example = "1")
		public Long company_id;

		@Schema(
				description = "微信授权方 appid（wechat_auth bind 且 service_type_info=2 命中才返回；未绑定/查询异常归 null）",
				example = "wx1234567890abcdef")
		public String authorizer_appid;

		@Schema(description = "账号类型（存储原值透传：admin/staff/merchant/distributor 等）", example = "staff")
		public Object operator_type;

		@Schema(description = "账号名（存储 username 非空白原样；空白/null 归「超级管理员」）", example = "张三")
		public String username;

		@Schema(description = "头像（存储值 toString；null 归空串）", example = "https://cdn.example.com/head/3.png")
		public String head_portrait;

		@Schema(description = "区域权限 ID（存储原值透传；staff 且 >0 时触发 distributor_ids 区域替换）", example = "0")
		public Object regionauth_id;

		@Schema(
				description = "更新时间（epoch 秒：数值 >1e12 按毫秒除 1000；LocalDateTime/Date/Timestamp 转秒；"
						+ "其他非 null 类型归 0；null 归 null）",
				example = "1700086400")
		public Long updated;

		@Schema(description = "商户 ID（存储原值透传）", example = "0")
		public Object merchant_id;

		@Schema(description = "是否商户主账号（存储原值透传）", example = "0")
		public Object is_merchant_main;

		@Schema(description = "是否分销商主账号（存储原值透传）", example = "0")
		public Object is_distributor_main;

		@Schema(
				description = "禁用标记（恒 int：数值取 intValue；字符串解析 int，非法/空白/null 归 0）",
				example = "0")
		public Integer is_disable;
	}
}