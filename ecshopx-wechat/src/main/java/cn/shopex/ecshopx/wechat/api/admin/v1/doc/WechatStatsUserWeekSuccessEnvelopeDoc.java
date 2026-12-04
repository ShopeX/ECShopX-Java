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
 * 仅 OpenAPI 文档；最近七天用户数据成功信封（标准 ApiResult，data=恒 7 行数组）。只读微信 getusersummary+getusercumulate 两次调用。
 * @Activated(routeAlias="wechat.stats.userWeekSummary")；类级 @ShopLog。
 */
@Schema(name = "WechatStatsUserWeekSuccessEnvelope")
public class WechatStatsUserWeekSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "七天行数组（恒 7 行）")
	public java.util.List<WechatStatsUserWeekRowDoc> data;
}
