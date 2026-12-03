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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；保存发票配置成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * FapiaoController.saveFapiaoset）。data 恒 9 键（CompanyBaseSettingService.toApiMap:292-304，setting 行 upsert 后重读）：
 * company_id/community_config/withdraw_bank/consumer_hotline/customer_switch/fapiao_config/fapiao_switch/created/updated。
 * fapiao_config 为存储 JSON 解码 Map（键名运行时决定——本端点将整个请求 map 序列化存储；空白/解码失败 → null）；
 * withdraw_bank 解码后移除 groupskf/pintuan 键（parseWithdrawBankForApi:329-338）；community_config 解码 Map（可 null）。
 * 副作用（@Transactional）：UPSERT setting（INSERT 或 UPDATE fapiao_config/fapiao_switch/updated）+ @ShopLog 非 GET 操作员日志；
 * 无异步/第三方。UPDATE 0 行/重读 null → ResourceException「未查询到更新数据」→ HTTP 200 嵌入 422。
 * 本方法无 @Activated；校验失败（fapiao_config/fapiao_switch 格式错误）→ BadRequestException → 嵌入 422。
 */
@Schema(name = "OrdersFapiaoSaveSuccessEnvelope")
public class OrdersFapiaoSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "公司基础设置行（恒 9 键）")
	public OrdersFapiaoSaveDataDoc data;

	@Schema(name = "OrdersFapiaoSaveData")
	public static class OrdersFapiaoSaveDataDoc {

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "社区相关设置（存储 JSON 解码 Map；键名运行时决定；空白/解码失败 → null；本端点不写入）", example = "{}")
		public Map<String, Object> community_config;

		@Schema(description = "提现支持银行类型（存储 JSON 解码 Map，**移除 groupskf/pintuan 键**；空白/解码失败 → null；本端点不写入）", example = "{}")
		public Map<String, Object> withdraw_bank;

		@Schema(description = "客服电话（可 null；本端点不写入）", example = "")
		public String consumer_hotline;

		@Schema(description = "客服开关（null 归一 0；本端点不写入）", example = "0")
		public Integer customer_switch;

		@Schema(
				description = "发票配置（**存储 JSON 解码 Map，键名运行时决定**——本端点将整个请求 map 序列化存储；"
						+ "消费侧证实键见 OrdersFapiaoSaveBody：fapiao_switch/username/password/app_id/key/url/interface_create/interface_query 及备选键；"
						+ "空白/解码失败 → null；example 为证实键真实样例）",
				example = "{\"fapiao_switch\":1,\"username\":\"示例平台账号\",\"password\":\"示例密码\",\"app_id\":\"示例appId\","
						+ "\"key\":\"0123456789abcdef\",\"url\":\"https://example.com/einvoice\",\"interface_create\":\"FPKJ\",\"interface_query\":\"FPCX\"}")
		public Map<String, Object> fapiao_config;

		@Schema(description = "发票开关（独立列；null 归一 0）", example = "1")
		public Integer fapiao_switch;

		@Schema(description = "创建时间（Unix 秒；INSERT 写入，UPDATE 保留）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；每次写入刷新；可 null）", example = "1700000000")
		public Integer updated;
	}
}