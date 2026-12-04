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
 * 仅 OpenAPI 文档；访问留存成功信封（标准 ApiResult）。
 * data 多态：yesterday / weekly 且窗口首日为周一 / monthly 且窗口首日为 1 号 → **微信单对象透传**（键见 WechatWxaStatsRetainRow）；
 * 否则 → **逐日对象数组**（7 或 30 个，每日调 dailyretain，ref_date 缺席/空白回填 yyyyMMdd）。
 * 副作用：微信 datacube 查询（只读）+ authorizer token 获取/刷新；无本地写库。
 * @Activated(routeAlias="wechat.wxa.stats.retaininfo")；POST 触发类级 @ShopLog；方法级 DINGO/DINGO_422；produces=application/json。
 */
@Schema(name = "WechatWxaStatsRetainSuccessEnvelope")
public class WechatWxaStatsRetainSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "微信留存数据：单对象（WechatWxaStatsRetainRow）或逐日对象数组（ref_date 回填）；其余键微信定义透传")
	public Object data;
}
