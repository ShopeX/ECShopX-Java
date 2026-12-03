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
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；百旺发票配置查询成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * InvoiceController.getBaiwangInvoiceSetting:257-261）。信封恒 success=true，data 三形态
 * （BaiwangInvoiceSettingService.getBaiwangInvoiceSetting:141-166）：
 * <ul>
 * <li>Redis 键 BaiwangInvoiceSetting:{company_id} 缺失/空白/读取异常 → {success:true,message:"配置不存在",data:[]}（configNotExistsPayload:168-174）；</li>
 * <li>存储 JSON 解析失败 → {success:true,data:null}（message 键省略）；</li>
 * <li>命中 → {success:true,data:配置对象}（message 键省略）；配置对象为设置端写侧 15 键白名单原样透传
 * （setBaiwangInvoiceSetting saveData:83-108：appKey/appSecret/username/password/orgAuthCode/taxNo/terminal/mobile/
 * drawer/payee/checker/tax_rate/api_url/token_url/updated_at）。</li>
 * </ul>
 * 副作用：无（只读 Redis；GET 不触发 @ShopLog；无异步/第三方/DB）。本方法无 @Activated。
 */
@Schema(name = "OrdersBaiwangInvoiceSettingGetSuccessEnvelope")
public class OrdersBaiwangInvoiceSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "查询结果信封（恒 success=true）")
	public OrdersBaiwangInvoiceSettingGetDataDoc data;

	@Schema(name = "OrdersBaiwangInvoiceSettingGetData")
	public static class OrdersBaiwangInvoiceSettingGetDataDoc {

		@Schema(description = "固定布尔 true（三形态均 true）", example = "true")
		public Boolean success;

		@Schema(description = "提示文案（**仅配置不存在形态返回**，固定「配置不存在」；命中/解析失败形态省略该键）", example = "配置不存在")
		public String message;

		@Schema(
				description = "配置载荷三形态：命中 → 15 键配置对象（见 OrdersBaiwangInvoiceSettingConfig）；"
						+ "配置不存在/Redis 读取异常 → [] 空数组（见 OrdersBaiwangInvoiceSettingEmptyArray）；"
						+ "存储 JSON 解析失败 → null（见 data-null example）",
				oneOf = {
					OrdersBaiwangInvoiceSettingConfigDoc.class,
					OrdersBaiwangInvoiceSettingEmptyArrayDoc.class
				})
		public Object data;
	}

	/** 配置对象 15 键。证据：setBaiwangInvoiceSetting saveData:83-108（写侧白名单，读侧原样透传）。 */
	@Schema(name = "OrdersBaiwangInvoiceSettingConfig")
	public static class OrdersBaiwangInvoiceSettingConfigDoc {

		@Schema(description = "百旺 appKey", example = "example-app-key")
		public String appKey;

		@Schema(description = "百旺 appSecret（原样返回）", example = "example-app-secret")
		public String appSecret;

		@Schema(description = "百旺账号用户名", example = "example-user")
		public String username;

		@Schema(description = "百旺账号密码（原样返回；设置端缺省空串）", example = "")
		public String password;

		@Schema(description = "组织授权码", example = "example-org-auth-code")
		public String orgAuthCode;

		@Schema(description = "销售方税号", example = "91310000MA1FL0000X")
		public String taxNo;

		@Schema(description = "终端号（可选，缺省空串）", example = "")
		public String terminal;

		@Schema(description = "手机号（可选，缺省空串）", example = "")
		public String mobile;

		@Schema(description = "开票人（可选，缺省空串）", example = "张三")
		public String drawer;

		@Schema(description = "收款人（可选，缺省空串）", example = "李四")
		public String payee;

		@Schema(description = "复核人（可选，缺省空串）", example = "王五")
		public String checker;

		@Schema(description = "税率（字符串；设置端缺省 0.03）", example = "0.03")
		public String tax_rate;

		@Schema(description = "百旺 API 地址（设置端解析后的 URL；缺省沙箱 https://sandbox-openapi.baiwang.com/router/rest）", example = "https://sandbox-openapi.baiwang.com/router/rest")
		public String api_url;

		@Schema(description = "百旺 token 地址（设置端解析后的 URL；缺省沙箱 https://sandbox-openapi.baiwang.com/auth/token）", example = "https://sandbox-openapi.baiwang.com/auth/token")
		public String token_url;

		@Schema(description = "配置更新时间（Unix 秒，设置端写入）", example = "1700000000")
		public Long updated_at;
	}

	@Schema(
			name = "OrdersBaiwangInvoiceSettingEmptyArray",
			description = "配置载荷空数组形态：**恒 []**（配置不存在/空白/Redis 读取异常时 List.of()，非对象）")
	public static class OrdersBaiwangInvoiceSettingEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}