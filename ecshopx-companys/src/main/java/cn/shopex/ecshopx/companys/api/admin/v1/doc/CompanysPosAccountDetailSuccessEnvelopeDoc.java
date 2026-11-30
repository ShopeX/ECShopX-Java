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

/**
 * 仅 OpenAPI 文档；POS账号详情成功信封，对应
 * {@code ApiResult.ok(PosStoreAccountQueryService.detail(jwt, id))}。
 * 证据：{@code PosStoreAccountQueryService.detail}（:122-127）→ requireReadable（:181-189）→
 * {@code toPublicRow}（:261-276，恒 12 键，不含密码）+ loadShops 门店名回填。
 * 字符串字段 null 归空串（blankToEmpty）；distributor_id 原值（可 null）；
 * shop_code/shop_name 无门店时归空串；created/updated 为 Unix 秒（updated 可 null）。
 */
@Schema(name = "CompanysPosAccountDetailSuccessEnvelope")
public class CompanysPosAccountDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "POS账号详情（恒 12 键，不含密码）")
	public CompanysPosAccountDetailDataDoc data;

	@Schema(name = "CompanysPosAccountDetailData", description = "POS账号公开字段（恒 12 键）")
	public static class CompanysPosAccountDetailDataDoc {

		@Schema(description = "POS账号自增 id", example = "1")
		public Long id;

		@Schema(description = "员工号（全局唯一，大小写不敏感；null 归空串）", example = "A01")
		public String employee_no;

		@Schema(description = "姓名（null 归空串）", example = "张三")
		public String name;

		@Schema(description = "邮箱（null 归空串）", example = "zhangsan@example.com")
		public String email;

		@Schema(description = "手机号（null 归空串）", example = "13800138000")
		public String mobile;

		@Schema(description = "角色（store_manager 店长 / supervisor 督导 / clerk 店员；null 归空串）",
				example = "clerk")
		public String role;

		@Schema(description = "归属门店 id（原值透传，可 null）", example = "10")
		public Long distributor_id;

		@Schema(description = "门店编码（门店回填；无门店归空串）", example = "S001")
		public String shop_code;

		@Schema(description = "门店名称（门店回填；无门店归空串）", example = "示例门店")
		public String shop_name;

		@Schema(description = "状态（enabled 启用 / disabled 禁用 / resigned 离职；null 归空串）", example = "enabled")
		public String status;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;
	}
}