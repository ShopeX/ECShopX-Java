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
 * 仅 OpenAPI 文档；发票配置查询成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * FapiaoController.getFapiaoset:54-59）。data 为**存储 fapiao_config JSON 透传**（键名运行时决定）：
 * CompanyBaseSettingService.getFapiaoset:76-86 —— SELECT setting 行缺失 / fapiao_config null/空白 → **[]**；
 * decodeFapiaoConfigForGet:306-316 —— JSON 解码为任意 JSON 值（通常对象），null 节点/解码失败 → []。
 * 存储值由 saveFapiaoset 写入（客户端 merged map 序列化）；系统消费侧证实键（HangxinFapiaoService:64-139）：
 * username/user_name/platform_no/app_id（账号备选）、password/pass_word/passWord（密码备选）、
 * key/des_key/secret_key/platform_key（DES 密钥备选）、url/endpoint/request_url（端点备选）、
 * interface_create/interfaceCode/fpkj_code（开票接口码）、interface_query/interface_query_code/fpcx_code（查询接口码）、appId。
 * **只读**：SELECT setting；无 DB 写/异步/第三方；GET 不触发 @ShopLog。
 * 本方法无 @Activated、无 BadRequest/Resource 路径 → 200 仅成功形态；失败仅真实 401/403/500。
 */
@Schema(name = "OrdersFapiaoGetSuccessEnvelope")
public class OrdersFapiaoGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "发票配置（**存储 fapiao_config JSON 透传，键名运行时决定**；通常对象）："
					+ "setting 行缺失/fapiao_config 空白/解码失败/null 节点 → **[]**；"
					+ "消费侧证实键（HangxinFapiaoService:64-139）：username/user_name/platform_no/app_id、password/pass_word/passWord、"
					+ "key/des_key/secret_key/platform_key、url/endpoint/request_url、interface_create/interfaceCode/fpkj_code、"
					+ "interface_query/interface_query_code/fpcx_code、appId；example 为证实键真实样例",
			example = "{\"username\":\"示例平台账号\",\"password\":\"示例密码\",\"app_id\":\"示例appId\","
					+ "\"key\":\"0123456789abcdef\",\"url\":\"https://example.com/einvoice\","
					+ "\"interface_create\":\"FPKJ\",\"interface_query\":\"FPCX\"}")
	public Object data;
}