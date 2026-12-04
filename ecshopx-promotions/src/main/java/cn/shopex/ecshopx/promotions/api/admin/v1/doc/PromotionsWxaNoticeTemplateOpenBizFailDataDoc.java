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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开通小程序通知模版业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsWxaNoticeTemplateOpenBizFailData")
public class PromotionsWxaNoticeTemplateOpenBizFailDataDoc {

	@Schema(description = "错误文案：template_name 必填・wxapp_appid 必填・scenes_name 必填・is_open 必填（硬编码）/"
			+ " 未查询到更新数据（行查无 / UPDATE 0 行 / content 序列化失败，本地化）/ scenes_name 无效或不支持（硬编码）/"
			+ " wxa_template_id 缺失，无法通过微信新增模版・wxa_template_id 缺失，无法删除微信侧模版（硬编码）/ send_time_desc 格式非法（硬编码）/"
			+ " 未启用微信小程序订阅消息模版 HTTP 调用，请在配置中开启 ecshopx.wechat.wxa.subscribe-template.http-enabled=true（NoOp 端口，本地化）/"
			+ " {微信 errmsg 透传}・微信接口未返回 priTmplId・微信接口错误・微信接口返回无法解析（HTTP 端口 add 失败族）",
			example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
