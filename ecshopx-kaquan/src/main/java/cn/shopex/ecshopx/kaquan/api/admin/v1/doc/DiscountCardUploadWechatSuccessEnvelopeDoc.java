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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；卡券推送至微信成功信封（标准 ApiResult，DiscountCardController.uploadToWechatCard）。
 * data 固定 {status:true}——**仅表示异步任务已入队**，非微信侧同步结果。
 * 副作用：派发 job:6:KaquanBundle\Jobs\UploadWechatCard 异步任务（Redis 队列，ASYNC，平台默认重试；
 * payload authorizer_appid/company_id/card_ids）；JWT 无有效 authorizer_appid 时任务仍入队、接口立即成功，
 * 异步执行时微信侧创建会失败或仅落库；类级 @ShopLog 于非 GET 完成后写操作员日志；无同步写库/第三方调用。
 */
@Schema(name = "DiscountCardUploadWechatSuccessEnvelope")
public class DiscountCardUploadWechatSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "提交结果")
	public DiscountCardUploadWechatDataDoc data;

	@Schema(name = "DiscountCardUploadWechatData")
	public static class DiscountCardUploadWechatDataDoc {

		@Schema(description = "固定 true（异步任务已入队；不代表微信侧同步成功）", example = "true")
		public Boolean status;
	}
}