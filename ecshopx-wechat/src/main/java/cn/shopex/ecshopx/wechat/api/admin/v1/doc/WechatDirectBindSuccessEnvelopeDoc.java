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
 * 仅 OpenAPI 文档；直连绑定成功信封（标准 ApiResult）。副作用：wechat_auth INSERT/换绑 UPDATE（is_direct=1）；
 * miniprogram 分支事务内另 UPSERT weapp（template_id=0/template_ver=1/audit_status=0/release_status=0/visit_status=1）；
 * 换 appid 时会员授权冲突校验（WechatDirectBindMemberConflictPort）。
 * @Activated(routeAlias="wechat.bind.direct")；POST 触发类级 @ShopLog；produces=application/json。
 */
@Schema(name = "WechatDirectBindSuccessEnvelope")
public class WechatDirectBindSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "绑定结果行（17 恒有 + 2 条件 + is_direct + appid）")
	public WechatDirectBindRowDoc data;
}
