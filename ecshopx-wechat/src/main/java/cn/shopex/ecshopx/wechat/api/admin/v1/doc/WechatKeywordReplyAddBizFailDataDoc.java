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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增关键字回复参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "WechatKeywordReplyAddBizFailData")
public class WechatKeywordReplyAddBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT 属性非 Map）/ 请填写必填参数（rule_name/keywords_rule/reply_type/reply_content 任一非法）/ 当前规则已存在，请换一个规则名称 / 请填写关键字（元素全被剔除）/ 关键字匹配模式只支持equal或者contain", example = "当前规则已存在，请换一个规则名称")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
