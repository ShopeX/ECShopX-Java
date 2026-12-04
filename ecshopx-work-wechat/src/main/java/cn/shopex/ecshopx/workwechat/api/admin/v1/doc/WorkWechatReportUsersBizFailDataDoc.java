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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；部门成员列表失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 */
@Schema(name = "WorkWechatReportUsersBizFailData")
public class WorkWechatReportUsersBizFailDataDoc {

	@Schema(description = "错误文案：company_id 缺失或无效（JWT）/ 参数格式错误（department_id 非整数）/ 您还没有配置企业微信信息！/ 企业微信配置无效 / 未设置企业微信corpid / 未设置导购小程序 / 导购小程序AgentID必填 / 导购小程序Secret必填 / 企业微信 access_token 不可用，请检查配置 / 企业微信接口调用失败 / 企业微信错误: errcode={code}, errmsg={msg}（user/list 业务失败原文拼接）", example = "参数格式错误")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
