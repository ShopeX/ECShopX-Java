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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信用户基本信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(body)}，
 * WechatFansController.getWxFansInfo:110-116，ApiResult&lt;Object&gt;）。data 为粉丝行（恒 18 键，见 WechatFansInfoRow）。
 * 证据：{@code WechatFansInfoService.getWxFansInfo}（:37-50）——query open_id null → open_id IS NULL；非 null → 精确（**无 company 过滤**）LIMIT 1；
 * 查无 → List.of()（空形态见 WechatFansInfoEmptyEnvelope，data=[]）。
 * 方法内无 JWT 校验（仅类级 AdminAuth 拦截器）；无 BadRequest/Resource 路径；DB 异常未捕获 → 真实 500。副作用：无（只读）。
 * @Activated(routeAlias="wxFans.info")。
 */
@Schema(name = "WechatFansInfoSuccessEnvelope")
public class WechatFansInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "微信粉丝行（恒 18 键）")
	public WechatFansInfoRowDoc data;
}