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
 * 仅 OpenAPI 文档；通知模板保存失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 */
@Schema(name = "WorkWechatMsgTemplateSaveBizFailData")
public class WorkWechatMsgTemplateSaveBizFailDataDoc {

	@Schema(description = "错误文案：没有该通知模版类型（枚举外）/ 企业微信通知模板标题长度在4-12个字符（title 非 String 或长度外）/ 企业微信通知模板内容长度在4-12个字符（description 同规则，文案原样称内容）/ 模版开启规则必填（disabled 缺席/null）/ 是否放大第一个内容（emphasis_first_item 缺席/null）/ 通知模板内容格式错误（content 非法 JSON 或类型非法）/ 未查询到更新数据（部分更新无行或 0 行）/ 通知模板内容数据异常（回读 content 非法 JSON）", example = "没有该通知模版类型")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
