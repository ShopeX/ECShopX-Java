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
 * 仅 OpenAPI 文档；企业员工列表行（list 元素）。
 * 证据：{@code EmployeeListService.rowToSnakeMap}（:207-228，18 键）+ getList（:180）追加 distributor_name；
 * name/mobile 经 sensitiveFieldEncryptor.decrypt 解密；datapass_block 真值时 name/mobile/member_mobile 脱敏。
 * 列类型取自 {@code EmployeeAdminListRow} DTO。
 */
@Schema(name = "EmployeeListRow")
public class EmployeeListRowDoc {

	@Schema(description = "员工 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "门店 ID（0 表示商城）", example = "0")
	public Integer distributor_id;

	@Schema(description = "操作员 ID", example = "1")
	public Integer operator_id;

	@Schema(description = "姓名（解密；datapass_block 真值时脱敏）", example = "张三")
	public String name;

	@Schema(description = "手机号（解密；datapass_block 真值时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "账号", example = "emp001")
	public String account;

	@Schema(description = "邮箱", example = "emp@example.com")
	public String email;

	@Schema(description = "授权码", example = "")
	public String auth_code;

	@Schema(description = "企业 ID", example = "1")
	public Long enterprise_id;

	@Schema(description = "会员 user_id", example = "0")
	public Long user_id;

	@Schema(description = "会员手机号（datapass_block 真值时脱敏）", example = "13900000000")
	public String member_mobile;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "是否禁用", example = "false")
	public Boolean disabled;

	@Schema(description = "企业编号", example = "ENT001")
	public String enterprise_sn;

	@Schema(description = "企业名称", example = "示例企业")
	public String enterprise_name;

	@Schema(description = "验证类型（qr_code/mobile/email/account）", example = "mobile")
	public String auth_type;

	@Schema(description = "门店名称（distributor_id=0 取商城自身名；否则按门店 ID lookup，缺省空串）", example = "示例门店")
	public String distributor_name;
}