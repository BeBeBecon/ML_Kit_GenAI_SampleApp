/*
 * Copyright 2025 Google LLC. All rights reserved.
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
package com.google.mlkit.genai.demo.kotlin

import android.os.Bundle
import androidx.core.content.ContextCompat
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.mlkit.genai.common.DownloadCallback
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.StreamingCallback
import com.google.mlkit.genai.demo.ContentItem
import com.google.mlkit.genai.demo.R
import com.google.mlkit.genai.summarization.Summarization
import com.google.mlkit.genai.summarization.SummarizationRequest
import com.google.mlkit.genai.summarization.SummarizationResult
import com.google.mlkit.genai.summarization.Summarizer
import com.google.mlkit.genai.summarization.SummarizerOptions
import com.google.mlkit.genai.summarization.SummarizerOptions.InputType
import com.google.mlkit.genai.summarization.SummarizerOptions.Language
import com.google.mlkit.genai.summarization.SummarizerOptions.OutputType

/**
 * ML Kit GenAI 要約APIのデモ画面
 * Gemini Nanoを使用してテキストの要約を行う
 */
class SummarizationActivity : TextInputBaseActivity() {
  
  // 要約設定パラメーター
  private var inputType = InputType.ARTICLE      // 入力タイプ（記事/会話）
  private var outputType = OutputType.ONE_BULLET // 出力形式（1-3個の要点）
  private var language = Language.JAPANESE       // 言語設定（日本語に変更）
  private var summarizer: Summarizer? = null     // 要約処理エンジン

  /**
   * アクティビティ初期化
   */
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // スピナー（プルダウン）の設定
    setUpInputAndOutputTypeSpinners()
    // 要約エンジンの初期化
    initSummarizer()
  }

  /**
   * レイアウトリソースIDを返す
   */
  override fun getLayoutResId(): Int {
    return R.layout.activity_summarization
  }

  /**
   * バッチ処理用の要約実行
   * @param request 要約対象のテキスト
   * @return 要約結果のリスト
   */
  override fun runInferenceForBatchTask(request: String): List<String> {
    try {
      val result = checkNotNull(summarizer)
        .runInference(SummarizationRequest.builder(request).build())
        .get()
      return listOf(result.summary)
    } catch (e: Exception) {
      return listOf("要約に失敗しました: ${e.message}")
    }
  }

  /**
   * アクティビティ終了時のクリーンアップ
   */
  override fun onDestroy() {
    super.onDestroy()
    summarizer?.close() // リソースの解放
  }

  /**
   * 使用中のベースモデル名を取得
   */
  override fun getBaseModelName(): ListenableFuture<String> {
    return checkNotNull(summarizer).baseModelName
  }

  /**
   * 機能の利用可能状態を確認
   */
  override fun checkFeatureStatus(): @FeatureStatus ListenableFuture<Int> {
    return checkNotNull(summarizer).checkFeatureStatus()
  }

  /**
   * モデルのダウンロード実行
   * @param callback ダウンロード進捗コールバック
   */
  override fun downloadFeature(callback: DownloadCallback): ListenableFuture<Void> {
    return checkNotNull(summarizer).downloadFeature(callback)
  }

  /**
   * 要約処理の実行（ストリーミング対応）
   * @param request テキスト要求
   * @param streamingCallback ストリーミング結果コールバック
   * @return 要約結果のFuture
   */
  override fun runInferenceImpl(
    request: ContentItem.TextItem,
    streamingCallback: StreamingCallback?,
  ): ListenableFuture<List<String>> {
    val summarizeRequest = SummarizationRequest.builder(request.text).build()
    
    // ストリーミング or 一括処理の選択
    val inferenceFuture = checkNotNull(summarizer).let { summarizer ->
      streamingCallback?.let { 
        summarizer.runInference(summarizeRequest, it) 
      } ?: summarizer.runInference(summarizeRequest)
    }

    // 結果をリスト形式に変換
    return Futures.transform<SummarizationResult, List<String>>(
      inferenceFuture,
      { summarizeResult -> listOf(summarizeResult!!.summary) },
      ContextCompat.getMainExecutor(this),
    )
  }

  /**
   * スピナー（設定用プルダウン）の初期化
   */
  private fun setUpInputAndOutputTypeSpinners() {
    // 入力タイプ選択（記事 or 会話）
    setupSpinner(R.id.input_type_spinner, R.array.summarization_input_types) { position ->
      inputType = when (position) {
        0 -> InputType.ARTICLE      // 記事
        1 -> InputType.CONVERSATION // 会話
        else -> inputType
      }
      initSummarizer() // 設定変更時に再初期化
    }
    
    // 出力形式選択（要点の数）
    setupSpinner(R.id.output_type_spinner, R.array.summarization_output_types) { position ->
      outputType = when (position) {
        0 -> OutputType.ONE_BULLET   // 1つの要点
        1 -> OutputType.TWO_BULLETS  // 2つの要点
        2 -> OutputType.THREE_BULLETS // 3つの要点
        else -> outputType
      }
      initSummarizer()
    }
    
    // 言語選択
    setupSpinner(R.id.language_spinner, R.array.summarization_languages) { position ->
      language = when (position) {
        0 -> Language.ENGLISH  // 英語
        1 -> Language.JAPANESE // 日本語
        2 -> Language.KOREAN   // 韓国語
        else -> language
      }
      initSummarizer()
    }
  }

  /**
   * 要約エンジンの初期化
   * 設定変更時に呼び出される
   */
  private fun initSummarizer() {
    // 既存のインスタンスを閉じる
    summarizer?.close()
    
    // 新しい設定でオプション作成
    val options = SummarizerOptions.builder(this)
      .setInputType(inputType)   // 入力タイプ設定
      .setOutputType(outputType) // 出力形式設定
      .setLanguage(language)     // 言語設定
      .build()
    
    // 要約クライアントを作成
    summarizer = Summarization.getClient(options)
    
    // AICore状態の詳細確認（デバッグ用）
    checkAICoreStatus()
    
    // プロセッサーをリセット
    resetProcessor()
  }
  
  /**
   * AICore/Gemini Nanoの状態詳細確認
   * デバッグ用の詳細ログを出力
   */
  private fun checkAICoreStatus() {
    val summarizer = this.summarizer ?: return
    
    android.util.Log.d("SummarizationActivity", "=== AICore状態確認開始 ===")
    android.util.Log.d("SummarizationActivity", "入力タイプ: $inputType")
    android.util.Log.d("SummarizationActivity", "出力タイプ: $outputType")
    android.util.Log.d("SummarizationActivity", "言語設定: $language")
    
    // 機能状態の確認
    val statusFuture = summarizer.checkFeatureStatus()
    com.google.common.util.concurrent.Futures.addCallback(
      statusFuture,
      object : com.google.common.util.concurrent.FutureCallback<Int> {
        override fun onSuccess(status: Int) {
          val statusText = when (status) {
            FeatureStatus.AVAILABLE -> "利用可能"
            FeatureStatus.UNAVAILABLE -> "利用不可"
            FeatureStatus.DOWNLOADABLE -> "ダウンロード必要"
            FeatureStatus.DOWNLOADING -> "ダウンロード中"
            else -> "不明な状態: $status"
          }
          android.util.Log.d("SummarizationActivity", "AICore機能状態: $statusText")
        }
        
        override fun onFailure(t: Throwable) {
          android.util.Log.e("SummarizationActivity", "AICore状態確認失敗", t)
          // 詳細なエラー情報を表示
          showAICoreErrorDetails(t)
        }
      },
      androidx.core.content.ContextCompat.getMainExecutor(this)
    )
  }
  
  /**
   * AICore関連のエラー詳細を表示
   */
  private fun showAICoreErrorDetails(error: Throwable) {
    android.util.Log.e("SummarizationActivity", "=== AICore エラー詳細 ===")
    android.util.Log.e("SummarizationActivity", "エラータイプ: ${error::class.java.simpleName}")
    android.util.Log.e("SummarizationActivity", "エラーメッセージ: ${error.message}")
    
    if (error is com.google.mlkit.genai.common.GenAiException) {
      android.util.Log.e("SummarizationActivity", "GenAiException詳細:")
      android.util.Log.e("SummarizationActivity", "- エラーコード: ${error.errorCode}")
      android.util.Log.e("SummarizationActivity", "- 原因: ${error.cause?.message}")
    }
    
    // デバイス情報も記録
    android.util.Log.d("SummarizationActivity", "=== デバイス情報 ===")
    android.util.Log.d("SummarizationActivity", "モデル: ${android.os.Build.MODEL}")
    android.util.Log.d("SummarizationActivity", "Android版本: ${android.os.Build.VERSION.RELEASE}")
    android.util.Log.d("SummarizationActivity", "APIレベル: ${android.os.Build.VERSION.SDK_INT}")
  }
}
