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
 * 仅 OpenAPI 文档；获取手机短信验证码（忘记密码）请求体（3 键），对应
 * {@code OperatorsController.getSmsCode} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后读取的 mobile/token/yzm（stringVal trim）。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody} 缺省 required=true：空体报「请求体不能为空」。
 * token/yzm 为图形验证码（forget 通道，checkImageVcode 校验后消费）。
 */
@Schema(
		name = "CompanysOperatorSmsCodeBody",
		description = "获取短信验证码请求体（3 键；query 与 body 双通道等价合并，同名键 body 优先）")
public class CompanysOperatorSmsCodeBodyDoc {

	@Schema(description = "手机号（trim 后须 ^1\\d{10}$，否则「手机号码错误」；须匹配 staff 账号）", example = "13800000000")
	public String mobile;

	@Schema(description = "图形验证码 token（forget 通道；空白报「请输入token」）", example = "9f2c4a1e7b3d5f8091a2b3c4d5e6f708")
	public String token;

	@Schema(description = "图形验证码（空白报「请输入vcode」；不符报「验证码错误」，命中即消费）", example = "A3K9")
	public String yzm;
}