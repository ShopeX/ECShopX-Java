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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；C端登录策略失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（H5AuthStrategy 各分支 ResourceException）固定文案：
 * local：缺少企业信息 / 用户名或密码错误 / 验证类型有误！ / 短信验证码错误 / 该邮箱未注册 / 邮箱未验证，请先完成验证 /
 * 邮箱验证码错误 / 手机号码未注册，请注册后登陆（silent=false 时）；
 * wxapp：缺少小程序ID / 小程序登录获取信息失败，请重试！ / 请您检查是否已经授权！ / 登录出错，请联系服务商！ / 请注册！ / 请您重新授权用户信息！；
 * checkUserAuth：用户信息错误，checkUserAuth / 登录验证错误。
 * **凭据被拒的软失败（resolver 空）不走本信封**，返回 data={token:false}。
 */
@Schema(
		name = "MembersFrontLoginBizFailEnvelope",
		description = "C端登录策略失败包装信封（HTTP 200，data.status_code=422）")
public class MembersFrontLoginBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontLoginBizFailDataDoc data;

	@Schema(name = "MembersFrontLoginBizFailData")
	public static class MembersFrontLoginBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "用户名或密码错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}