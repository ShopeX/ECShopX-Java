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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；企业微信登录成功 data（恒 13 键全字符串）。
 * 副作用：jscode2session 出站；导购行 work_clear_userid 回填/工号转换（营销中心出站）；work_configid/qrcode addContactWay 出站回填；Redis frontSession3rd:{session_key} 写会话（TTL 604800s）。
 */
@Schema(name = "CompanysWorkWechatLoginData")
public class CompanysWorkWechatLoginDataDoc {

	@Schema(description = "会话 key（=session_key；Redis frontSession3rd:{key} TTL 7 天）", example = "")
	public String session3rd;

	@Schema(description = "公司 id（字符串）", example = "")
	public String company_id;

	@Schema(description = "手机号（null → 空串）", example = "")
	public String phoneNumber;

	@Schema(description = "店铺 id（字符串；null/false/空 → 0）", example = "")
	public String distributor_id;

	@Schema(description = "头像（null → 空串）", example = "")
	public String avatar;

	@Schema(description = "导购名", example = "")
	public String salesperson_name;

	@Schema(description = "导购类型", example = "")
	public String salesperson_type;

	@Schema(description = "导购 id", example = "")
	public String salesperson_id;

	@Schema(description = "店铺名（必填守卫非空白）", example = "")
	public String store_name;

	@Schema(description = "企业微信 userid", example = "")
	public String work_userid;

	@Schema(description = "职位", example = "")
	public String salesperson_job;

	@Schema(description = "员工状态（String.valueOf）", example = "")
	public String employee_status;

	@Schema(description = "店铺编码（null → 空串）", example = "")
	public String shop_code;
}
