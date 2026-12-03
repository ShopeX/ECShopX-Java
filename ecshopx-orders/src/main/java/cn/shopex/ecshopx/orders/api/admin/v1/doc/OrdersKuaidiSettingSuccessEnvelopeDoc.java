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
 * 仅 OpenAPI 文档；快递配置成功信封（**标准 ApiResult**，KuaidiController.getKuaidiSetting:112）。
 * data 双形态（KuaidiSettingRedisService.getKuaidiSetting:147-171）：
 * Redis {kdniao|kuaidi100}KuaidiSetting:{sha1(companyId)} 缺失/空白/JSON 解析失败/非对象 → **[]（空数组）**；
 * 对象 → 存储键透传 + **is_open 覆盖为 Boolean**（kuaidiTypeOpenConfig:{sha1(companyId)} 精确等于请求 kuaidi_type）。
 * 固定键证据（消费方）：kdniao → EBusinessID/ApiKey（空则回退 appkey）/request_type（缺省 8001，KdniaoTrackQueryService:64-75）；
 * kuaidi100 → app_key/app_secret（Kuaidi100TrackQueryService:66-70）。保存端 config 整体透传，可含其他键（不列契约）。
 * kuaidi_type 缺失/非法 → BadRequest「快递类型无效」→ OrdersAdminV1ExceptionAdvice → HTTP 200 + data.status_code=422。
 * 副作用：无（Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="trade.kuaidi.setting.get")。
 */
@Schema(name = "OrdersKuaidiSettingSuccessEnvelope")
public class OrdersKuaidiSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"快递配置：**对象（存储键透传 + is_open 布尔覆盖）或 []（Redis 缺失/解析失败/非对象）**。"
							+ "kdniao 消费键：EBusinessID/ApiKey（回退 appkey）/request_type（缺省 8001）；"
							+ "kuaidi100 消费键：app_key/app_secret；is_open=当前启用渠道是否等于请求 kuaidi_type",
			oneOf = {OrdersKuaidiSettingKdniaoDataDoc.class, OrdersKuaidiSettingKuaidi100DataDoc.class})
	public Object data;

	/** kdniao 配置对象。证据：KdniaoTrackQueryService.queryTraces:64-75 + getKuaidiSetting:164-170。 */
	@Schema(name = "OrdersKuaidiSettingKdniaoData", description = "快递鸟配置对象（kuaidi_type=kdniao；未配置时 data 为 []）")
	public static class OrdersKuaidiSettingKdniaoDataDoc {

		@Schema(description = "快递鸟用户 ID（消费方必填，空 → 查询时「无效的快递查询配置」）", example = "1234567")
		public String EBusinessID;

		@Schema(description = "快递鸟 ApiKey（优先；空则回退 appkey）", example = "xxxx-xxxx-xxxx")
		public String ApiKey;

		@Schema(description = "快递鸟 appkey（ApiKey 为空时的回退键）", example = "")
		public String appkey;

		@Schema(description = "快递鸟请求类型（消费缺省 8001 即时查询）", example = "8001")
		public String request_type;

		@Schema(description = "当前启用渠道是否为 kdniao（**服务端覆盖写入，Boolean**）", example = "true")
		public Boolean is_open;
	}

	/** kuaidi100 配置对象。证据：Kuaidi100TrackQueryService.queryTraces:66-70 + getKuaidiSetting:164-170。 */
	@Schema(name = "OrdersKuaidiSettingKuaidi100Data", description = "快递100配置对象（kuaidi_type=kuaidi100；未配置时 data 为 []）")
	public static class OrdersKuaidiSettingKuaidi100DataDoc {

		@Schema(description = "快递100 授权 Key（签名密钥；消费方必填）", example = "XXXXXXXX")
		public String app_key;

		@Schema(description = "快递100 customer（消费方必填；提交表单 customer=app_secret）", example = "ABCDEF1234567890")
		public String app_secret;

		@Schema(description = "当前启用渠道是否为 kuaidi100（**服务端覆盖写入，Boolean**）", example = "false")
		public Boolean is_open;
	}
}