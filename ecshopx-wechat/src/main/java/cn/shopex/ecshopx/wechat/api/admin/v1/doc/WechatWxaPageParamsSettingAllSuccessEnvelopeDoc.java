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
 * 仅 OpenAPI 文档；保存页面配置全集成功信封（标准 ApiResult）。
 * 副作用（事务）：按 config 逐行 UPDATE（id>0）/INSERT（回填自增 id）wechat_weapp_setting + 同步默认语言分表；未出现的既有行连语言分表一并删除。
 * @Activated(routeAlias="wechat.wxa.pageparams.setting.all.set")；POST 触发类级 @ShopLog；方法级 DINGO/DINGO_400；produces=application/json。
 */
@Schema(name = "WechatWxaPageParamsSettingAllSuccessEnvelope")
public class WechatWxaPageParamsSettingAllSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public WechatWxaPageParamsSettingAllDataDoc data;
}
