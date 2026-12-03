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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存发票配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：FapiaoController.saveFapiaoset merged=query+body（body 覆盖）+
 * CompanyBaseSettingService.saveFapiaoset:88-116 / applyFapiaoPatchToEntity:192-204：
 * **整个 merged map（非空时）序列化存入 fapiao_config 列**（键名运行时决定，客户端自定义；序列化失败 → 422「fapiao_config 格式错误」）；
 * **fapiao_switch 特殊解析**入独立列（parseFapiaoSwitchLoose:206-224：Number→intValue / 整数字符串→parseInt；
 * Boolean/其他类型/非数字字符串 → 422「fapiao_switch 格式错误」；null 值跳过）。
 * 无必填键（空 map 为 no-op upsert：无行则 INSERT 空配置行）。
 * 下列字段为代码证实键：fapiao_switch（本服务解析）+ 消费侧 HangxinFapiaoService:64-139 读取的发票接口配置键
 * （各备选组首键；备选键同样透传存储）。company_id 由 Operator JWT 注入。
 */
@Schema(
		name = "OrdersFapiaoSaveBody",
		description = "保存发票配置请求体（整个 map 透传存储 fapiao_config；fapiao_switch 特殊解析；无必填键）")
public class OrdersFapiaoSaveBodyDoc {

	@Schema(
			description = "发票开关（可选；独立列特殊解析：Number 取 intValue / 整数字符串 parseInt；"
					+ "Boolean/其他类型/非数字字符串 → 422「fapiao_switch 格式错误」；null 跳过；同时随 map 存入 fapiao_config）",
			example = "1")
	public Object fapiao_switch;

	@Schema(description = "发票平台账号（可选；消费侧证实键，备选 user_name/platform_no/app_id；透传存储 fapiao_config）", example = "示例平台账号")
	public Object username;

	@Schema(description = "发票平台密码（可选；消费侧证实键，备选 pass_word/passWord；透传存储）", example = "示例密码")
	public Object password;

	@Schema(description = "平台 appId（可选；消费侧证实键，备选 appId；透传存储）", example = "示例appId")
	public Object app_id;

	@Schema(description = "DES 密钥（可选；消费侧证实键，备选 des_key/secret_key/platform_key；透传存储）", example = "0123456789abcdef")
	public Object key;

	@Schema(description = "发票接口端点（可选；消费侧证实键，备选 endpoint/request_url；透传存储）", example = "https://example.com/einvoice")
	public Object url;

	@Schema(description = "开票接口码（可选；消费侧证实键，备选 interfaceCode/fpkj_code；透传存储）", example = "FPKJ")
	public Object interface_create;

	@Schema(description = "查询接口码（可选；消费侧证实键，备选 interface_query_code/fpcx_code；透传存储）", example = "FPCX")
	public Object interface_query;
}