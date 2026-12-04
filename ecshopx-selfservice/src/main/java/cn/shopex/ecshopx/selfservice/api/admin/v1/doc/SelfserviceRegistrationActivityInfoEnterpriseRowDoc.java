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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名活动详情 enterprise_list 元素（enterpriseToRow 14 键 + 派生 distributor_name）。
 * enterprises 按 ID 直查**不带公司过滤（实现如此）**；店铺元数据 distributor_id=0 映射为平台自营（getDistributorSelfSimpleInfo）。
 */
@Schema(name = "SelfserviceRegistrationActivityInfoEnterpriseRow")
public class SelfserviceRegistrationActivityInfoEnterpriseRowDoc {

	@Schema(description = "企业ID", example = "8")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺ID（0=平台自营）", example = "12")
	public Integer distributor_id;

	@Schema(description = "操作员ID", example = "1")
	public Integer operator_id;

	@Schema(description = "企业名称", example = "示例科技有限公司")
	public String name;

	@Schema(description = "企业编号", example = "ENT0008")
	public String enterprise_sn;

	@Schema(description = "企业 logo URL", example = "https://cdn.example.com/ent/8.png")
	public String logo;

	@Schema(description = "二维码背景图 URL", example = "")
	public String qr_code_bg_image;

	@Schema(description = "是否启用员工校验", example = "false")
	public Boolean is_employee_check_enabled;

	@Schema(description = "认证方式（实体默认 mobile）", example = "mobile")
	public String auth_type;

	@Schema(description = "是否禁用", example = "false")
	public Boolean disabled;

	@Schema(description = "排序", example = "0")
	public Integer sort;

	@Schema(description = "创建时间（Unix 秒）", example = "1764000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764000000")
	public Integer updated;

	@Schema(description = "店铺名称（按 distributor_id 查 distributor.name，**不带公司过滤**；**distributor_id=0 时取平台自营信息 name**；店铺缺失为空串；**仅当至少解析出一个店铺元数据行时才写入本键**）", example = "城东门店")
	public String distributor_name;
}
