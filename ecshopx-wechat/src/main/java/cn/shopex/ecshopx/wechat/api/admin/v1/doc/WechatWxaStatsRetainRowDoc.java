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
 * 仅 OpenAPI 文档；访问留存单日/单窗口对象（微信 getweanalysisappiddaily/weekly/monthlyretaininfo 响应透传；仓库仅处理后列固定键，其余键微信定义原样返回）。
 * ref_date：逐日聚合形态下缺席/空白 → 回填该日 yyyyMMdd；微信单对象形态原样透传。
 */
@Schema(name = "WechatWxaStatsRetainRow")
public class WechatWxaStatsRetainRowDoc {

	@Schema(description = "统计日期 yyyyMMdd（逐日聚合时缺席/空白回填该日；微信原样键）", example = "20261203")
	public String ref_date;
}
