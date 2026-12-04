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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；供应商列表行（SupplierListService.buildRow，**恒 18 键 + 条件键 check_state（is_check 0/1/2 时）**）。
 * 时间键为纯字符串（与详情/审核的 Carbon 对象不同）。
 */
@Schema(name = "SupplierListRow")
public class SupplierListRowDoc {

	@Schema(description = "供应商ID", example = "5")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "供应商名称", example = "示例供应商")
	public String supplier_name;

	@Schema(description = "联系人（默认空串）", example = "李四")
	public String contact;

	@Schema(description = "联系电话（明文；LIKE 过滤按库内原值）", example = "13700137000")
	public String mobile;

	@Schema(description = "营业执照", example = "https://cdn.example.com/lic/5.jpg")
	public String business_license;

	@Schema(description = "微信二维码 URL", example = "")
	public String wechat_qrcode;

	@Schema(description = "客服电话", example = "400-000-0000")
	public String service_tel;

	@Schema(description = "开户行", example = "示例银行")
	public String bank_name;

	@Schema(description = "银行账号（明文）", example = "6222000000000000")
	public String bank_account;

	@Schema(description = "审核状态（0 待审/1 通过/2 拒绝；库内原值）", example = "1")
	public Long is_check;

	@Schema(description = "审核备注", example = "资质齐全")
	public String audit_remark;

	@Schema(description = "汇付/Adapay 商户号")
	public String adapay_mch_id;

	@Schema(description = "微信 openid")
	public String wx_openid;

	@Schema(description = "操作员ID", example = "5")
	public Long operator_id;

	@Schema(description = "入驻时间（**yyyy-MM-dd HH:mm:ss 字符串**（Asia/Shanghai，无微秒/无 Carbon 对象——与详情/审核不同）；null → null）", example = "2026-12-01 09:00:00")
	public String add_time;

	@Schema(description = "修改时间（字符串，规则同 add_time）", example = "2026-12-04 10:00:00")
	public String modify_time;

	@Schema(description = "审核状态文案（**条件键：is_check ∈ {0,1,2}**；按请求语言 i18n：待审核/审核通过/审核拒绝（zh_CN），Pending Audit/Audit Passed/Audit Rejected（根 bundle 英文））", example = "审核通过")
	public String check_state;

	@Schema(description = "操作员登录名（operators.login_name 当前公司查询；operator_id≤0/查无/name null → 恒 \"?\"）", example = "supplier001")
	public String login_name;
}
