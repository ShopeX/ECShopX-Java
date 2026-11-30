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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定企业微信手机号请求体（5 键均必填），对应 DTO
 * {@code BindWorkWechatMobileRequest}（全 @NotBlank）。Bean Validation 按
 * companyId/workUserid/checkToken/mobile/vcode 顺序取首条违规，失败 HTTP 200 + data.status_code=422 + data.errors。
 * logintype 强制 workwechatbind（短信 + 重绑定 token 校验后 upsert distributor_work_wechat_rel 并签发 JWT）。
 */
@Schema(
		name = "CompanysOperatorWorkwechatBindMobileBody",
		description = "绑定企业微信手机号请求体（5 键均必填；@FlexibleBody 缺省 required=true，空体报「请求体不能为空」）")
public class CompanysOperatorWorkwechatBindMobileBodyDoc {

	@Schema(description = "租户 ID（必填；空白「company_id必填」；服务侧 trim 后须可解析为 long）", example = "100",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String company_id;

	@Schema(description = "企业微信成员 userid（必填；空白「work_userid必填」；与 company_id 组成重绑定 Redis 键）",
			example = "ZhangSan", requiredMode = Schema.RequiredMode.REQUIRED)
	public String work_userid;

	@Schema(description = "重绑定校验 token（必填；空白「check_token不能为空」；须等于 Redis bind:workwechat:{cid}:{workUserid} "
			+ "的值（TTL 300s，由企业微信 oauth 登录 unbound 分支写入），不符「校验信息失效，请重新绑定」）",
			example = "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6", requiredMode = Schema.RequiredMode.REQUIRED)
	public String check_token;

	@Schema(description = "手机号（必填；空白「请输入手机号码」；trim 后须 ^1[3456789]\\d{9}$，否则「请输入合法手机号码」；"
			+ "须命中 operator_type=staff 的 operators 行，否则「需关联云店手机号」）",
			example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
	public String mobile;

	@Schema(description = "短信验证码（必填；空白「请输入短信验证码」；login 通道 6 位码，"
			+ "与 Redis operator-sms:verify:login:{mobile} 比对（TTL 180s），不符「短信验证码错误」）",
			example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
	public String vcode;
}